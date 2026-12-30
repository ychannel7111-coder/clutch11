package com.example.data

/**
 * Public client configuration for Clutch11.
 * Note: Supabase's publishable key (sb_publishable_...) is designed for client apps
 * and enforced server-side via Row Level Security (RLS) and RPC functions.
 */
object ClutchConfig {
    const val SUPABASE_URL = "https://zfvyakqlwrkuyyfrmkvc.supabase.co"
    const val SUPABASE_PUBLISHABLE_KEY = "sb_publishable_ggyOK04U_dVY0XEzJcC7Kw_H4nNWPbC"

    /**
     * Clutch11 Google AdMob Rewarded Ad Unit ID.
     * Note: While the app is pending AdMob review or not yet linked to Google Play,
     * AdMob may temporarily return no-fill for live requests.
     */
    const val ADMOB_REWARDED_AD_UNIT_ID = "ca-app-pub-5004555377780087/6573450382"
}

