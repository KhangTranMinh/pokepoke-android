package com.khangtm.pokepoke.feature.featureflag.api

/** Features the backend can switch on and off; [key] is the name in `GET v1/features` (backend `docs/api.md` §13). */
enum class AppFeature(val key: String) {
    CREDIT_BALANCE("credit_balance"),
    EVENT_TRACKING("event_tracking"),
    CROSS_PLATFORM_DEMO("cross_platform_demo"),
    QUIZ("quiz"),
    CHATBOT("chatbot"),
    REWARDS("rewards"),
    COLLECTION("collection"),
    TOPUP("topup"),
    SUBSCRIPTION("subscription"),
    APPEARANCE("appearance"),
    INAPP("inapp"),
}
