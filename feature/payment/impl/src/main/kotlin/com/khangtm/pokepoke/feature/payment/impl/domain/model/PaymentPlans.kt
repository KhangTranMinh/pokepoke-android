package com.khangtm.pokepoke.feature.payment.impl.domain.model

/** The subscription half of what is on sale; both empty while the server has `subscription` off. */
internal data class PaymentPlans(val plans: List<SubscriptionPlan>, val benefits: List<PlanBenefit>)
