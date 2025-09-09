package brcomkassin.collections.common

@FunctionalInterface
interface Adapter<X, Y> {
    fun adapt(x: X): Y
}
