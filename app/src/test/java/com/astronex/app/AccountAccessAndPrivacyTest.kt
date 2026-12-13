package com.astronex.app

import com.astronex.app.data.FamilyProfileDoc
import com.astronex.app.data.UserProfileDoc
import com.astronex.app.i18n.AppI18n
import com.astronex.app.model.AccountState
import com.astronex.app.model.EntitlementTier
import com.astronex.app.model.FeatureAccessPolicy
import com.astronex.app.model.LanguageCode
import com.astronex.app.model.NavTab
import com.astronex.app.state.AstroRashiViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AccountAccessAndPrivacyTest {

    @Test
    fun verifyThreeUserStatesAndFreeTierParityPolicy() {
        val guestState = FeatureAccessPolicy.resolveAccountState(isAuthenticated = false, isPremiumVerified = false)
        val regFreeState = FeatureAccessPolicy.resolveAccountState(isAuthenticated = true, isPremiumVerified = false)
        val premiumState = FeatureAccessPolicy.resolveAccountState(isAuthenticated = true, isPremiumVerified = true)

        assertEquals(AccountState.GUEST, guestState)
        assertEquals(AccountState.REGISTERED_FREE, regFreeState)
        assertEquals(AccountState.VERIFIED_PREMIUM, premiumState)

        assertEquals(EntitlementTier.FREE_ENTITLEMENT, FeatureAccessPolicy.resolveEntitlement(guestState))
        assertEquals(EntitlementTier.FREE_ENTITLEMENT, FeatureAccessPolicy.resolveEntitlement(regFreeState))
        assertEquals(EntitlementTier.PREMIUM_ENTITLEMENT, FeatureAccessPolicy.resolveEntitlement(premiumState))

        // Guest and Registered Free share exact same feature entitlements; only persistence differs
        assertFalse(FeatureAccessPolicy.canPersistPersonalData(guestState))
        assertFalse(FeatureAccessPolicy.canSaveChatHistory(guestState))
        assertTrue(FeatureAccessPolicy.canPersistPersonalData(regFreeState))
        assertTrue(FeatureAccessPolicy.canSaveChatHistory(regFreeState))

        assertTrue(FeatureAccessPolicy.canAccessFreeTools(guestState))
        assertTrue(FeatureAccessPolicy.canViewBirthChart(guestState))
        assertTrue(FeatureAccessPolicy.canViewPanchang(guestState))
        assertTrue(FeatureAccessPolicy.canUseAiWithinFreeLimits(guestState))

        assertFalse(FeatureAccessPolicy.canAccessPremiumTools(FeatureAccessPolicy.resolveEntitlement(guestState)))
        assertFalse(FeatureAccessPolicy.canAccessPremiumTools(FeatureAccessPolicy.resolveEntitlement(regFreeState)))
        assertTrue(FeatureAccessPolicy.canAccessPremiumTools(FeatureAccessPolicy.resolveEntitlement(premiumState)))
    }

    @Test
    fun verifyGuestStartsUnauthenticatedAndInMemoryEditsStayNonPersistent() {
        val vm = AstroRashiViewModel()
        assertFalse(vm.isAuthenticated.value)
        assertEquals(AccountState.GUEST, vm.accountState.value)
        assertEquals(EntitlementTier.FREE_ENTITLEMENT, vm.entitlementTier.value)
        assertEquals("Guest Traveler", vm.user.value.name)
        assertFalse(vm.hasUnsavedGuestChartEdits.value)

        // Guest edits birth chart in memory only
        vm.updateActiveBirthDetails(
            name = "Aarav Guest",
            relation = "Self",
            birthDate = "1995-03-21",
            birthTime = "08:15",
            birthPlace = "Mumbai, India",
            latitude = 19.0760,
            longitude = 72.8777,
            timezone = "Asia/Kolkata",
            gender = "Male"
        )

        assertFalse(vm.isAuthenticated.value)
        assertEquals(AccountState.GUEST, vm.accountState.value)
        assertEquals("Aarav Guest", vm.activeProfile.value.name)
        assertEquals("1995-03-21", vm.activeProfile.value.birthDate)
        assertTrue(vm.hasUnsavedGuestChartEdits.value)

        // Guest changing language/settings does not force login or grant premium
        vm.setLanguage(LanguageCode.HI)
        assertEquals(LanguageCode.HI, vm.language.value)
        assertEquals(EntitlementTier.FREE_ENTITLEMENT, vm.entitlementTier.value)

        // Guest profile remains accessible (both Guest & Authenticated can view Profile)
        vm.setActiveTab(NavTab.PROFILE)
        assertEquals(NavTab.PROFILE, vm.activeTab.value)
    }

    @Test
    fun verifyLoginDoesNotGrantPremiumAndLogoutResetsToCleanGuest() {
        val vm = AstroRashiViewModel()
        vm.demoLogin()

        assertTrue(vm.isAuthenticated.value)
        assertEquals(AccountState.REGISTERED_FREE, vm.accountState.value)
        assertEquals(EntitlementTier.FREE_ENTITLEMENT, vm.entitlementTier.value)
        assertFalse(vm.user.value.isPremium)

        // Play Billing alone grants VERIFIED_PREMIUM
        vm.syncEntitlementsFromBilling(isPremium = true, isAdFree = true)
        assertEquals(AccountState.VERIFIED_PREMIUM, vm.accountState.value)
        assertEquals(EntitlementTier.PREMIUM_ENTITLEMENT, vm.entitlementTier.value)
        assertTrue(vm.user.value.isPremium)

        // Logout clears user identity back to clean Guest while respecting verified Play Billing
        vm.logout()
        assertFalse(vm.isAuthenticated.value)
        assertEquals("Guest Traveler", vm.user.value.name)
        assertEquals("unauthenticated", vm.authSessionMode.value)
        assertEquals(NavTab.HOME, vm.activeTab.value)
        assertNotNull(vm.activeProfile.value)

        // If Play Billing is inactive, state returns cleanly to GUEST + FREE_ENTITLEMENT
        vm.syncEntitlementsFromBilling(isPremium = false, isAdFree = false)
        assertEquals(AccountState.GUEST, vm.accountState.value)
        assertEquals(EntitlementTier.FREE_ENTITLEMENT, vm.entitlementTier.value)
    }

    @Test
    fun verifyFirestoreProfileDocumentFields() {
        val userDoc = UserProfileDoc(
            id = "uid_abc",
            displayName = "Ananya",
            email = "ananya@example.com",
            gender = "Female",
            avatarUrl = "https://example.com/avatar.jpg",
            notificationsEnabled = false,
            analyticsConsent = true
        )
        assertEquals("Female", userDoc.gender)
        assertEquals("https://example.com/avatar.jpg", userDoc.avatarUrl)
        assertFalse(userDoc.notificationsEnabled)
        assertTrue(userDoc.analyticsConsent)

        val familyDoc = FamilyProfileDoc(
            id = "fam_1",
            userId = "uid_abc",
            name = "Rohan",
            relation = "Brother",
            birthDate = "1999-10-10",
            birthTime = "11:45",
            birthPlace = "Pune, India",
            latitude = 18.5204,
            longitude = 73.8567,
            timezone = "Asia/Kolkata",
            gender = "Male"
        )
        val mapped = familyDoc.toBirthProfile()
        assertEquals("Male", mapped.gender)
        assertEquals("Rohan", mapped.name)
    }

    @Test
    fun verifyLifeInsightsAndCosmicBlueprintPdfExportAndShareLockedForFreeAndNonLoggedIn() {
        // Non-logged-in users cannot export or share PDFs even if a flag were true
        assertFalse(FeatureAccessPolicy.canExportOrShareLifeInsightsPdf(isAuthenticated = false, isPremiumVerified = false))
        assertFalse(FeatureAccessPolicy.canExportOrShareLifeInsightsPdf(isAuthenticated = false, isPremiumVerified = true))
        assertFalse(FeatureAccessPolicy.canExportOrShareCosmicBlueprintPdf(isAuthenticated = false, isPremiumVerified = false))
        assertFalse(FeatureAccessPolicy.canExportOrShareCosmicBlueprintPdf(isAuthenticated = false, isPremiumVerified = true))

        // Logged-in Free users cannot export or share Life Insights or Cosmic Blueprint PDFs
        assertFalse(FeatureAccessPolicy.canExportOrShareLifeInsightsPdf(isAuthenticated = true, isPremiumVerified = false))
        assertFalse(FeatureAccessPolicy.canExportOrShareCosmicBlueprintPdf(isAuthenticated = true, isPremiumVerified = false))

        // Only authenticated Premium users can export or share
        assertTrue(FeatureAccessPolicy.canExportOrShareLifeInsightsPdf(isAuthenticated = true, isPremiumVerified = true))
        assertTrue(FeatureAccessPolicy.canExportOrShareCosmicBlueprintPdf(isAuthenticated = true, isPremiumVerified = true))
    }

    @Test
    fun verifyAllFifteenLanguagesTranslateKeysAndUpdateViewModelState() {
        val vm = AstroRashiViewModel()
        val keySubset = listOf(
            "nav.home",
            "nav.charts",
            "nav.matching",
            "nav.panchang",
            "nav.reports",
            "common.sign_in",
            "common.create_account",
            "home.hero_title",
            "reports.export_pdf",
            "store.title",
            "profile.account_title"
        )

        LanguageCode.entries.forEach { lang ->
            vm.setLanguage(lang)
            assertEquals(lang, vm.language.value)
            assertEquals(lang, vm.user.value.language)
            keySubset.forEach { key ->
                val translated = AppI18n.t(lang, key)
                assertTrue("Translation blank for $lang -> $key", translated.isNotBlank())
                assertTrue("Fallback missed key for $lang -> $key", translated != key)
            }
            if (lang != LanguageCode.EN) {
                assertFalse(
                    "Expected localized home.hero_title for $lang",
                    AppI18n.t(lang, "home.hero_title") == AppI18n.t(LanguageCode.EN, "home.hero_title")
                )
            }
        }
    }
}
