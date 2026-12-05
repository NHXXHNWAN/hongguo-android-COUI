package com.hongguo.android

import com.hongguo.account.AccountSessionStatus
import org.junit.Assert.assertEquals
import org.junit.Test

class StartupLoginTest {
    @Test fun waitsForLocalAccountThenShowsLoginWhenSignedOut() {
        assertEquals(StartupLoginRoute.LOADING, startupLoginRoute(false, AccountSessionStatus.RESTORING, false))
        assertEquals(StartupLoginRoute.LOGIN, startupLoginRoute(false, AccountSessionStatus.SIGNED_OUT, false))
    }

    @Test fun savedAccountDoesNotWaitForNetworkVerification() {
        assertEquals(StartupLoginRoute.HOME, startupLoginRoute(false, AccountSessionStatus.RESTORING, true))
        assertEquals(StartupLoginRoute.HOME, startupLoginRoute(false, AccountSessionStatus.NEEDS_VERIFICATION, true))
    }

    @Test fun completedLoginOpensHomeForEitherSessionType() {
        assertEquals(StartupLoginRoute.HOME, startupLoginRoute(false, AccountSessionStatus.LOGGED_IN, true))
        assertEquals(StartupLoginRoute.HOME, startupLoginRoute(false, AccountSessionStatus.WEBSITE_ONLY, false))
    }

    @Test fun dismissedLoginStaysDismissedAcrossSessionChanges() {
        for (status in AccountSessionStatus.entries) {
            assertEquals(StartupLoginRoute.HOME, startupLoginRoute(true, status, false))
        }
    }
}
