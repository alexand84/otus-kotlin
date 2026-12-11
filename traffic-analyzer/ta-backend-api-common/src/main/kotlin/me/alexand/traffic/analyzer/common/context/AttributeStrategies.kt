package me.alexand.traffic.analyzer.common.context

import kotlin.properties.ReadWriteProperty
import kotlin.reflect.KProperty

/**
 * @author Alexander Sidorov
 */
class RequiredAttribute<T : Any>(private val customKey: String? = null) :
    ReadWriteProperty<HandlerContext, T> {

        @Suppress("UNCHECKED_CAST")
    override fun getValue(thisRef: HandlerContext, property: KProperty<*>): T {
        val key = customKey ?: property.name
        return thisRef.attributes[key] as? T
            ?: throw IllegalStateException("Атрибут '$key' не найден или имеет неверный тип")
    }

    override fun setValue(thisRef: HandlerContext, property: KProperty<*>, value: T) {
        val key = customKey ?: property.name
        thisRef.attributes[key] = value
    }
}

class OptionalAttribute<T : Any>(private val customKey: String? = null) : ReadWriteProperty<HandlerContext, T?> {
    @Suppress("UNCHECKED_CAST")
    override fun getValue(thisRef: HandlerContext, property: KProperty<*>): T? {
        val key = customKey ?: property.name
        return thisRef.attributes[key] as? T
    }

    override fun setValue(thisRef: HandlerContext, property: KProperty<*>, value: T?) {
        val key = customKey ?: property.name
        if (value == null) thisRef.attributes.remove(key)
        else thisRef.attributes[key] = value
    }
}

class DefaultAttribute<T : Any>(
    private val customKey: String? = null,
    private val defaultValueFactory: () -> T
) : ReadWriteProperty<HandlerContext, T> {
    @Suppress("UNCHECKED_CAST")
    override fun getValue(thisRef: HandlerContext, property: KProperty<*>): T {
        val key = customKey ?: property.name
        return thisRef.attributes.getOrPut(key) { defaultValueFactory() } as T
    }

    override fun setValue(thisRef: HandlerContext, property: KProperty<*>, value: T) {
        val key = customKey ?: property.name
        thisRef.attributes[key] = value
    }
}