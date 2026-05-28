/*
 * CityDB v4 Solar - Solar Potential Analysis for CityGML Semantic 3D City Models
 * Copyright (C) 2015-2026 Chair of Geoinformatics, Technical University of Munich (TUM)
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
 *
 * Authors:
 *   - Bruno Willenborg
 *   - Maximilian Sindram
 *   - Thomas H. Kolbe (thomas.kolbe@tum.de)
 *
 * The implementation is based on concepts and findings developed
 * at the Chair of Geoinformatics, Technical University of Munich (TUM),
 * all of which have been published in articles and technical reports.
 */
package texture.interpolation;

public abstract class Interpolation {

    /**
     * return a bloated array.
     *
     * @param newi
     * @param newj
     * @return
     */
    public double[][] bloatPointIJArray(int newi, int newj) {
        return new double[newj][newi];
    }

    /**
     * Return instance of <code>double[][]</code> with doubled size of input array
     * minus 1.
     *
     * @param newi
     * @param newj
     * @return
     */
    public double[][] bloatPointIJArrayInner(int newi, int newj) {
        return new double[newj - 1][newi - 1];
    }

    /**
     * Return instance of <code>double[][]</code> with doubled size of input array
     * plus 1.
     *
     * @param newi
     * @param newj
     * @return
     */
    public double[][] bloatPointIJArrayOuter(int newi, int newj) {
        return new double[newj + 1][newi + 1];
    }

}
