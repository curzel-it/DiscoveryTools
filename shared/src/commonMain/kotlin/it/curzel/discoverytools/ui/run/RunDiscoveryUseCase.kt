package it.curzel.discoverytools.ui.run

import it.curzel.discoverytools.discovery.DiscoveryMethod
import it.curzel.discoverytools.discovery.ProbeEvent
import it.curzel.discoverytools.domain.DiscoveryTarget
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.merge

class RunDiscoveryUseCase {
    operator fun invoke(
        targets: List<DiscoveryTarget>,
        methods: List<DiscoveryMethod>,
    ): Flow<DiscoveryEvent> {
        val flows: List<Flow<DiscoveryEvent>> = targets.flatMap { target ->
            methods.map { method ->
                flow {
                    emit(DiscoveryEvent.Started(method, target))
                    var foundCount = 0
                    method.run(target).collect { step ->
                        when (step) {
                            is ProbeEvent.Found -> {
                                foundCount++
                                emit(DiscoveryEvent.Found(method, target, step.host))
                            }
                            is ProbeEvent.Probed -> emit(DiscoveryEvent.Progressed(method, target))
                        }
                    }
                    emit(DiscoveryEvent.Finished(method, target, foundCount))
                }
            }
        }
        return flows.merge().flowOn(Dispatchers.Default)
    }
}
