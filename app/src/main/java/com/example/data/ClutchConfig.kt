package com.example.data

/**
 * Public client configuration for Clutch11.
 * Note: Supabase's publishable key (sb_publishable_...) is designed for client apps
 * and enforced server-side via Row Level Security (RLS) and RPC functions.
 */
object ClutchConfig {
    const val SUPABASE_URL = "https://zfvyakqlwrkuyyfrmkvc.supabase.co"
    const val SUPABASE_PUBLISHABLE_KEY = "sb_publishable_ggyOK04U_dVY0XEzJcC7Kw_H4nNWPbC"
    const val OWNER_UPI_ID = "9921751235@slc"
    const val OWNER_UPI_NAME = "CLUTCH11 ESPORTS"

    /**
     * Official Google AdMob test Rewarded Ad Unit ID.
     * Replace this (and the APPLICATION_ID in AndroidManifest.xml) with your own
     * AdMob IDs from https://admob.google.com to start earning real ad revenue.
     */
    const val ADMOB_REWARDED_AD_UNIT_ID = "ca-app-pub-3940256099942544/5224354917"
}

