package com.sellmate.app.data.repository

import androidx.room.withTransaction
import com.sellmate.app.auth.PasswordHasher
import com.sellmate.app.data.local.AppDatabase
import com.sellmate.app.data.local.ArticleWithRelations
import com.sellmate.app.data.local.DashboardSnapshot
import com.sellmate.app.data.local.StatsSnapshot
import com.sellmate.app.data.local.entity.ArticleEntity
import com.sellmate.app.data.local.entity.CategoryEntity
import com.sellmate.app.data.local.entity.ListingPriceEntity
import com.sellmate.app.data.local.entity.LotAllocationEntity
import com.sellmate.app.data.local.entity.LotEntity
import com.sellmate.app.data.local.entity.PhotoEntity
import com.sellmate.app.data.local.entity.PublicationEntity
import com.sellmate.app.data.local.entity.UserEntity
import com.sellmate.app.domain.model.ArticleCondition
import com.sellmate.app.domain.model.ArticleStatus
import com.sellmate.app.domain.model.Platform
import com.sellmate.app.domain.model.UserRole
import com.sellmate.app.domain.usecase.CalculateMarginUseCase
import com.sellmate.app.domain.usecase.ExportPayload
import com.sellmate.app.domain.usecase.FormatExportUseCase
import com.sellmate.app.domain.usecase.GenerateReferenceUseCase
import com.sellmate.app.domain.usecase.ValidatePublicationUseCase
import kotlinx.coroutines.flow.Flow

class SellmateRepository(
    private val db: AppDatabase,
    private val passwordHasher: PasswordHasher = PasswordHasher(),
    private val generateReferenceUseCase: GenerateReferenceUseCase = GenerateReferenceUseCase(),
    private val validatePublicationUseCase: ValidatePublicationUseCase = ValidatePublicationUseCase(),
    private val calculateMarginUseCase: CalculateMarginUseCase = CalculateMarginUseCase(),
    private val formatExportUseCase: FormatExportUseCase = FormatExportUseCase()
) {
    private data class SalesNegotiationStats(
        val totalSoldAfterNegoCents: Long,
        val totalListedBeforeNegoCents: Long,
        val negotiatedSalesCount: Long
    )

    data class NewArticleInput(
        val title: String,
        val description: String,
        val categoryCode: String,
        val condition: ArticleCondition,
        val internalNotes: String,
        val purchasePriceCents: Int,
        val photoUris: List<String>
    )

    data class ExportPreview(
        val payload: ExportPayload,
        val marginGrossCents: Int,
        val marginPercent: Double
    )

    suspend fun bootstrapDefaults() {
        db.withTransaction {
            db.categoryDao().insertAll(DEFAULT_CATEGORIES)
            if (db.userDao().countUsers() == 0L) {
                val salt = passwordHasher.generateSalt()
                val hash = passwordHasher.hash(DEFAULT_ADMIN_PASSWORD, salt)
                db.userDao().insert(
                    UserEntity(
                        email = DEFAULT_ADMIN_EMAIL,
                        passwordHash = hash,
                        passwordSalt = salt,
                        role = UserRole.ADMIN,
                        createdAtEpochMs = System.currentTimeMillis(),
                        isActive = true
                    )
                )
            }
        }
    }

    fun observeCategories(): Flow<List<CategoryEntity>> = db.categoryDao().observeActiveCategories()

    fun observeAllCategories(): Flow<List<CategoryEntity>> = db.categoryDao().observeAllCategories()

    fun observeUsers(): Flow<List<UserEntity>> = db.userDao().observeAll()

    suspend fun saveCategory(code: String, label: String) {
        val normalizedCode = code.trim().uppercase()
        val normalizedLabel = label.trim()
        require(normalizedCode.length == 3) { "Le code catégorie doit avoir 3 caractères" }
        require(normalizedLabel.isNotEmpty()) { "Le libellé catégorie est obligatoire" }

        val existing = db.categoryDao().getAll().firstOrNull { it.code == normalizedCode }
        if (existing == null) {
            db.categoryDao().insert(
                CategoryEntity(
                    code = normalizedCode,
                    label = normalizedLabel,
                    isSystem = false,
                    isActive = true
                )
            )
            return
        }

        db.categoryDao().update(existing.copy(label = normalizedLabel, isActive = true))
    }

    suspend fun disableOrDeleteCategory(code: String) {
        val normalizedCode = code.trim().uppercase()
        val existing = db.categoryDao().getAll().firstOrNull { it.code == normalizedCode } ?: return

        if (existing.isSystem) {
            db.categoryDao().setActive(normalizedCode, false)
        } else {
            db.categoryDao().deleteCustomCategory(normalizedCode)
        }
    }

    fun observeCatalog(
        searchText: String,
        categoryCode: String?,
        status: ArticleStatus?,
        publishedOn: Platform?,
        minTargetPriceCents: Int?,
        maxTargetPriceCents: Int?
    ): Flow<List<ArticleWithRelations>> = db.articleDao().observeArticles(
        searchText = searchText,
        categoryCode = categoryCode,
        status = status,
        publishedOn = publishedOn,
        minTargetPriceCents = minTargetPriceCents,
        maxTargetPriceCents = maxTargetPriceCents
    )

    fun observeArticleById(articleId: Long): Flow<ArticleWithRelations?> =
        db.articleDao().observeArticleById(articleId)

    suspend fun createArticle(input: NewArticleInput): Long {
        val normalizedTitle = input.title.trim()
        val normalizedDescription = input.description.trim()
        val normalizedCategoryCode = input.categoryCode.trim().uppercase()
        val normalizedNotes = input.internalNotes.trim()
        val normalizedPhotoUris = input.photoUris.map { it.trim() }.filter { it.isNotEmpty() }.distinct()

        require(normalizedTitle.isNotEmpty()) { "Titre obligatoire" }
        require(normalizedDescription.isNotEmpty()) { "Description obligatoire" }
        require(normalizedCategoryCode.length == 3) { "Code catégorie invalide" }
        require(input.purchasePriceCents >= 0) { "Prix d'achat ne peut pas être négatif" }

        return db.withTransaction {
            val category = db.categoryDao().getAll()
                .firstOrNull { it.code == normalizedCategoryCode && it.isActive }
            require(category != null) { "Catégorie inexistante ou inactive" }

            val references = db.articleDao().getReferencesForCategory(normalizedCategoryCode)
            val reference = generateReferenceUseCase.execute(normalizedCategoryCode, references)
            val now = System.currentTimeMillis()

            val articleId = db.articleDao().insert(
                ArticleEntity(
                    internalReference = reference,
                    title = normalizedTitle,
                    description = normalizedDescription,
                    categoryCode = normalizedCategoryCode,
                    condition = input.condition,
                    internalNotes = normalizedNotes,
                    status = ArticleStatus.IN_STOCK,
                    purchasePriceCents = input.purchasePriceCents,
                    createdAtEpochMs = now,
                    updatedAtEpochMs = now
                )
            )

            if (normalizedPhotoUris.isNotEmpty()) {
                val photos = normalizedPhotoUris.mapIndexed { index, uri ->
                    PhotoEntity(
                        articleId = articleId,
                        contentUri = uri,
                        position = index
                    )
                }
                db.photoDao().insertAll(photos)
            }

            articleId
        }
    }

    suspend fun upsertListingPrices(articleId: Long, pricesByPlatform: Map<Platform, Int>) {
        pricesByPlatform.values.forEach { price ->
            require(price >= 0) { "Prix plateforme invalide (négatif)" }
        }
        val entities = pricesByPlatform.map { (platform, priceCents) ->
            ListingPriceEntity(articleId = articleId, platform = platform, targetPriceCents = priceCents)
        }
        db.listingPriceDao().upsertAll(entities)
    }

    suspend fun archiveOrDeleteArticle(articleId: Long): Boolean {
        val raw = db.articleDao().getByIdRaw(articleId) ?: return false

        if (raw.status == ArticleStatus.SOLD) {
            db.articleDao().updateStatus(articleId, ArticleStatus.ARCHIVED, System.currentTimeMillis())
            return true
        }

        db.articleDao().delete(articleId)
        return true
    }

    suspend fun updateArticleStatus(articleId: Long, status: ArticleStatus) {
        db.articleDao().updateStatus(articleId, status, System.currentTimeMillis())
    }

    suspend fun buildExportPreview(articleId: Long, platform: Platform): ExportPreview {
        val article = db.articleDao().getArticleById(articleId)
            ?: error("Article introuvable")

        val photoCount = article.photos.size
        when (val validation = validatePublicationUseCase.execute(article.article.purchasePriceCents, photoCount)) {
            ValidatePublicationUseCase.Result.Valid -> Unit
            is ValidatePublicationUseCase.Result.Invalid -> error(validation.reason)
        }

        val selectedPrice = article.listingPrices.firstOrNull { it.platform == platform }?.targetPriceCents
            ?: error("Prix de vente manquant pour ${platform.name}")

        val payload = formatExportUseCase.execute(
            platform = platform,
            title = article.article.title,
            description = article.article.description,
            categoryCode = article.article.categoryCode,
            priceCents = selectedPrice,
            photoUris = article.photos.map { it.contentUri }
        )

        val margin = calculateMarginUseCase.execute(
            purchasePriceCents = article.article.purchasePriceCents,
            salePriceCents = selectedPrice
        )

        return ExportPreview(
            payload = payload,
            marginGrossCents = margin.grossMarginCents,
            marginPercent = margin.marginPercent
        )
    }

    suspend fun registerPublication(
        articleId: Long,
        platform: Platform,
        publishedPriceCents: Int,
        externalUrl: String? = null
    ) {
        require(publishedPriceCents >= 0) { "Prix publié ne peut pas être négatif" }
        val now = System.currentTimeMillis()
        db.withTransaction {
            db.publicationDao().insert(
                PublicationEntity(
                    articleId = articleId,
                    platform = platform,
                    publishedAtEpochMs = now,
                    publishedPriceCents = publishedPriceCents,
                    externalUrl = externalUrl,
                    lastUpdatedEpochMs = now
                )
            )
            db.articleDao().updateStatus(articleId, ArticleStatus.PUBLISHED, now)
        }
    }

    suspend fun registerSale(articleId: Long, soldPriceCents: Int, platform: Platform) {
        require(soldPriceCents >= 0) { "Prix de vente ne peut pas être négatif" }
        val now = System.currentTimeMillis()
        db.withTransaction {
            db.publicationDao().insert(
                PublicationEntity(
                    articleId = articleId,
                    platform = platform,
                    publishedAtEpochMs = now,
                    publishedPriceCents = soldPriceCents,
                    isActive = false,
                    lastUpdatedEpochMs = now
                )
            )
            db.articleDao().updateStatus(articleId, ArticleStatus.SOLD, now)
        }
    }

    suspend fun dashboardSnapshot(): DashboardSnapshot {
        val invested = db.articleDao().totalInvestedCents()
        val salesStats = computeSalesNegotiationStats()
        val sold = salesStats.totalSoldAfterNegoCents
        val profit = sold - invested
        val totalItems = db.articleDao().countAll()
        val soldItems = db.articleDao().countSold()

        val rotation = if (totalItems == 0L) 0.0 else soldItems.toDouble() / totalItems.toDouble()

        return DashboardSnapshot(
            totalInvestedCents = invested,
            totalSoldCents = sold,
            estimatedNetProfitCents = profit,
            stockRotationRate = rotation
        )
    }

    suspend fun statsSnapshot(): StatsSnapshot {
        val inStock = db.articleDao().countByStatus(ArticleStatus.IN_STOCK)
        val published = db.articleDao().countByStatus(ArticleStatus.PUBLISHED)
        val sold = db.articleDao().countByStatus(ArticleStatus.SOLD)
        val archived = db.articleDao().countByStatus(ArticleStatus.ARCHIVED)
        val invested = db.articleDao().totalInvestedCents()
        val salesStats = computeSalesNegotiationStats()
        val soldAfterNego = salesStats.totalSoldAfterNegoCents
        val listedBeforeNego = salesStats.totalListedBeforeNegoCents
        val profit = soldAfterNego - invested
        val deltaNego = soldAfterNego - listedBeforeNego
        return StatsSnapshot(
            inStockCount = inStock,
            publishedCount = published,
            soldCount = sold,
            archivedCount = archived,
            totalCount = inStock + published + sold + archived,
            totalInvestedCents = invested,
            totalSoldAfterNegoCents = soldAfterNego,
            estimatedNetProfitCents = profit,
            totalListedBeforeNegoCents = listedBeforeNego,
            negotiationDeltaCents = deltaNego,
            negotiatedSalesCount = salesStats.negotiatedSalesCount
        )
    }

    private suspend fun computeSalesNegotiationStats(): SalesNegotiationStats {
        val publicationsByArticle = db.publicationDao().getAll().groupBy { it.articleId }
        var soldAfterNego = 0L
        var listedBeforeNego = 0L
        var negotiatedCount = 0L

        publicationsByArticle.forEach { (articleId, publications) ->
            val finalSale = publications
                .filter { !it.isActive }
                .maxByOrNull { it.publishedAtEpochMs }
                ?: return@forEach

            val listedForSale = publications
                .filter {
                    it.isActive &&
                        it.platform == finalSale.platform &&
                        it.publishedAtEpochMs <= finalSale.publishedAtEpochMs
                }
                .maxByOrNull { it.publishedAtEpochMs }
                ?.publishedPriceCents
                ?: db.listingPriceDao().getForArticle(articleId)
                    .firstOrNull { it.platform == finalSale.platform }
                    ?.targetPriceCents
                ?: finalSale.publishedPriceCents

            soldAfterNego += finalSale.publishedPriceCents.toLong()
            listedBeforeNego += listedForSale.toLong()

            if (listedForSale != finalSale.publishedPriceCents) {
                negotiatedCount += 1
            }
        }

        return SalesNegotiationStats(
            totalSoldAfterNegoCents = soldAfterNego,
            totalListedBeforeNegoCents = listedBeforeNego,
            negotiatedSalesCount = negotiatedCount
        )
    }

    fun observeLots() = db.lotDao().observeLots()

    suspend fun createLot(name: String, totalCostCents: Int, quantity: Int): Long {
        val normalizedName = name.trim()
        require(normalizedName.isNotEmpty()) { "Le nom du lot est obligatoire" }
        require(totalCostCents > 0) { "Le coût total du lot doit être positif" }
        require(quantity > 0) { "La quantité du lot doit être > 0" }

        return db.lotDao().insertLot(
            LotEntity(
                name = normalizedName,
                totalCostCents = totalCostCents,
                quantity = quantity,
                purchasedAtEpochMs = System.currentTimeMillis()
            )
        )
    }

    suspend fun allocateLotAutomatically(lotId: Long, articleIds: List<Long>) {
        val lot = db.lotDao().getLotById(lotId) ?: return
        val normalizedArticleIds = articleIds.filter { it > 0 }.distinct()
        if (normalizedArticleIds.isEmpty()) return
        require(normalizedArticleIds.size <= lot.quantity) {
            "Le lot contient ${lot.quantity} article(s) max"
        }

        val existing = db.lotDao().getAllocations(lotId)
        if (existing.isNotEmpty()) return

        val baseCost = lot.totalCostCents / normalizedArticleIds.size
        var remainder = lot.totalCostCents % normalizedArticleIds.size

        val entities = normalizedArticleIds.map { articleId ->
            val extra = if (remainder > 0) 1 else 0
            remainder -= extra
            LotAllocationEntity(
                lotId = lotId,
                articleId = articleId,
                allocatedCostCents = baseCost + extra,
                manual = false
            )
        }

        db.lotDao().upsertAllocations(entities)
    }

    suspend fun allocateLotManually(lotId: Long, allocations: Map<Long, Int>) {
        val lot = db.lotDao().getLotById(lotId) ?: return
        val normalized = allocations
            .filterKeys { it > 0 }
            .mapValues { (_, costCents) -> costCents }

        if (normalized.isEmpty()) return
        require(normalized.values.none { it < 0 }) { "Allocation négative interdite" }
        require(normalized.size <= lot.quantity) { "Trop d'articles pour ce lot" }
        require(normalized.values.sum() == lot.totalCostCents) {
            "La somme des allocations doit être égale au coût total du lot"
        }

        val entities = normalized.map { (articleId, costCents) ->
            LotAllocationEntity(
                lotId = lotId,
                articleId = articleId,
                allocatedCostCents = costCents,
                manual = true
            )
        }
        db.lotDao().upsertAllocations(entities)
    }

    suspend fun login(email: String, password: String): UserEntity? {
        val normalizedEmail = email.trim().lowercase()
        if (normalizedEmail.isBlank() || password.isBlank()) return null
        val user = db.userDao().findByEmail(normalizedEmail) ?: return null
        val valid = passwordHasher.verify(password, user.passwordSalt, user.passwordHash)
        return if (valid && user.isActive) user else null
    }

    suspend fun createUser(email: String, password: String, role: UserRole): Long {
        val normalizedEmail = email.trim().lowercase()
        require(normalizedEmail.contains("@")) { "Email invalide" }
        require(password.length >= 8) { "Mot de passe trop court" }
        require(db.userDao().findByEmail(normalizedEmail) == null) { "Cet utilisateur existe déjà" }

        val salt = passwordHasher.generateSalt()
        val hash = passwordHasher.hash(password, salt)

        return db.userDao().insert(
            UserEntity(
                email = normalizedEmail,
                passwordHash = hash,
                passwordSalt = salt,
                role = role,
                createdAtEpochMs = System.currentTimeMillis()
            )
        )
    }

    companion object {
        const val DEFAULT_ADMIN_EMAIL = "admin@sellmate.local"
        const val DEFAULT_ADMIN_PASSWORD = "Sellmate123!"

        private val DEFAULT_CATEGORIES = listOf(
            CategoryEntity(code = "LIV", label = "Livres", isSystem = true),
            CategoryEntity(code = "VET", label = "Vêtements", isSystem = true),
            CategoryEntity(code = "JEU", label = "Jeux vidéo / Consoles", isSystem = true),
            CategoryEntity(code = "ELE", label = "Électronique", isSystem = true),
            CategoryEntity(code = "MOB", label = "Mobilier / Déco", isSystem = true),
            CategoryEntity(code = "VAI", label = "Vaisselle", isSystem = true),
            CategoryEntity(code = "BAR", label = "Barbie & Poupées", isSystem = true),
            CategoryEntity(code = "VHS", label = "VHS & Cassettes vidéo", isSystem = true)
        )
    }
}
