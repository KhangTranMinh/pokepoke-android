package com.khangtm.pokepoke.buildlogic.structure

import java.io.Serializable

/** One `[[rules]]` entry: a module matching [from] (and not [except]) must not depend on a module matching [to]. */
data class ArchitectureRule(
    val from: List<String>,
    val except: List<String>,
    val to: List<String>,
    val reason: String,
) : Serializable
