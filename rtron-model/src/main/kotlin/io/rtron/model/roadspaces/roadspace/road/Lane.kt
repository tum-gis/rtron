/*
 * Copyright 2019-2026 Chair of Geoinformatics, Technical University of Munich
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package io.rtron.model.roadspaces.roadspace.road

import arrow.core.None
import arrow.core.Option
import arrow.core.Some
import arrow.core.getOrElse
import io.rtron.math.analysis.function.univariate.UnivariateFunction
import io.rtron.model.roadspaces.identifier.LaneIdentifier
import io.rtron.model.roadspaces.roadspace.attribute.AttributeList

/**
 * Represents a lane within a lane section.
 *
 * @param id identifier of the lane
 * @param width width of the lane as parametric function
 * @param innerHeightOffset extra vertical offset height on the inner lane boundary
 * @param outerHeightOffset extra vertical offset height on the outer lane boundary
 * @param level if true, the lane is kept on level; if false, superelevation is applied to the lane
 * @param roadMarks list of road markings, which are placed on the outer lane boundary
 * @param predecessors list of predecessor lane ids
 * @param successors list of successor lane ids
 * @param attributes information attributes to the lane
 */
data class Lane(
    val id: LaneIdentifier,
    val width: UnivariateFunction,
    val innerHeightOffset: UnivariateFunction,
    val outerHeightOffset: UnivariateFunction,
    val level: Boolean,
    val roadMarks: List<RoadMark>,
    val predecessors: List<Int>,
    val successors: List<Int>,
    val type: LaneType,
    val laneMaterial: Option<LaneMaterial>,
    val direction: Option<LaneDirection>,
    val laneAccess: List<LaneAccess>,
    val attributes: AttributeList,
) {
    // Properties and Initializers
    init {
        require(id.isLeft() || id.isRight()) { "Identifier must be either for a left or right lane." }
    }

    // Methods

    /**
     * Returns the lane change that is permitted by all [roadMarks] and thus along the entire lane. If the lane has no
     * road marks, [None] is returned.
     */
    fun getLaneChange(): Option<LaneChange> {
        if (roadMarks.isEmpty()) {
            return None
        }

        val increasePermitted = roadMarks.all { it.laneChange == LaneChange.BOTH || it.laneChange == LaneChange.INCREASE }
        val decreasePermitted = roadMarks.all { it.laneChange == LaneChange.BOTH || it.laneChange == LaneChange.DECREASE }

        val combinedLaneChange =
            when {
                increasePermitted && decreasePermitted -> LaneChange.BOTH
                increasePermitted -> LaneChange.INCREASE
                decreasePermitted -> LaneChange.DECREASE
                else -> LaneChange.NONE
            }
        return Some(combinedLaneChange)
    }

    /**
     * Returns true, if a lane change from this lane to the adjacent outer lane is permitted.
     * Lane ids increase from right to left, so that the outer lane has a higher id on the left and a lower id on the right side.
     */
    fun isLaneChangeToOuterLanePermitted(): Boolean =
        when (getLaneChange().getOrElse { LaneChange.BOTH }) {
            LaneChange.BOTH -> true
            LaneChange.INCREASE -> id.isLeft()
            LaneChange.DECREASE -> id.isRight()
            LaneChange.NONE -> false
        }

    /**
     * Returns true, if a lane change from the adjacent outer lane to this lane is permitted.
     * Lane ids increase from right to left, so that the outer lane has a higher id on the left and a lower id on the right side.
     */
    fun isLaneChangeFromOuterLanePermitted(): Boolean =
        when (getLaneChange().getOrElse { LaneChange.BOTH }) {
            LaneChange.BOTH -> true
            LaneChange.INCREASE -> id.isRight()
            LaneChange.DECREASE -> id.isLeft()
            LaneChange.NONE -> false
        }
}

/**
 * Represents the center lane of a lane section. This lane has no width and is therefore geometrically represented as
 * line.
 *
 * @param id identifier of the lane, whereby the lane id is zero
 * @param level if true, the road markings are kept on level; if false, superelevation is applied to the lane
 * @param roadMarks list of road markings, which are placed in the middle of the center lane
 * @param attributes information attributes to the lane
 */
data class CenterLane(
    val id: LaneIdentifier,
    val level: Boolean = false,
    val roadMarks: List<RoadMark> = emptyList(),
    val type: LaneType = LaneType.NONE,
    val attributes: AttributeList = AttributeList.EMPTY,
) {
    // Properties and Initializers
    init {
        require(id.isCenter()) { "Identifier must be suited for a center lane." }
    }
}
