package com.ringlebell.signkorean.domain

/** Regions that can be selected as a focused learning deck from Home. */
enum class LearningRegion(val catalogId: String) {
    SEOUL("seoul"),
    BUSAN("busan"),
    JEJU("jeju"),
    JEONJU("jeonju"),
    DAEJEON("daejeon"),
}
