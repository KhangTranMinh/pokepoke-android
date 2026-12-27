package com.khangtm.pokepoke.feature.shop.impl.domain.model

/** The subscription half of the Shop; both empty while the server has `subscription` off. */
internal data class ShopPlans(val plans: List<SubscriptionPlan>, val benefits: List<PlanBenefit>)
