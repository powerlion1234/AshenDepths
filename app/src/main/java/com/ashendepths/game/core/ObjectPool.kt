package com.ashendepths.game.core

interface Poolable {
    var active: Boolean
}

/** Fixed-capacity pool; objects are preallocated and reused (no allocations during gameplay). */
class ObjectPool<T : Poolable>(val capacity: Int, factory: () -> T) {
    @JvmField val items: ArrayList<T> = ArrayList(capacity)
    private var cursor = 0

    init {
        for (i in 0 until capacity) items.add(factory())
    }

    fun obtain(): T? {
        for (i in 0 until capacity) {
            val idx = (cursor + i) % capacity
            val it = items[idx]
            if (!it.active) {
                cursor = (idx + 1) % capacity
                it.active = true
                return it
            }
        }
        return null
    }

    fun activeCount(): Int {
        var n = 0
        for (i in 0 until capacity) if (items[i].active) n++
        return n
    }

    fun clear() {
        for (i in 0 until capacity) items[i].active = false
    }
}
