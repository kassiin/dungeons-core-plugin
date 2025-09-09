package brcomkassin.collections.api

import brcomkassin.collections.dao.model.CollectionProgression

data class PlayerCollection(val collectionProgression: CollectionProgression, val stage: Int) {
}
