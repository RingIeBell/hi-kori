package com.ringlebell.signkorean.domain.usecase

import com.ringlebell.signkorean.domain.CollectedSign
import com.ringlebell.signkorean.domain.port.CollectedSignStore

class ListCollectedSigns(private val store: CollectedSignStore) { suspend operator fun invoke() = store.list() }
class SaveCollectedSign(private val store: CollectedSignStore) { suspend operator fun invoke(sign: CollectedSign) = store.save(sign) }
class RemoveCollectedSign(private val store: CollectedSignStore) { suspend operator fun invoke(id: String) = store.remove(id) }
