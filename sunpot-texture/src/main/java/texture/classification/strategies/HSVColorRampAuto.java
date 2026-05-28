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
package texture.classification.strategies;

import texture.classification.Classification;
import texture.classification.ClassificationStrategy;
import texture.classification.context.ClassificationContext;

import java.awt.*;
import java.util.Arrays;

/**
 * Implementation of colorramp classification strategy.
 */
public class HSVColorRampAuto extends Classification
  implements ClassificationStrategy, Cloneable {

    @Override
    public int[][] colorRamp(double[][] initPoints) {

        double delta = getDelta(initPoints);
        int[][] rgb = new int[initPoints.length][initPoints[0].length];
        for (int y = 0; y < initPoints.length; y++) {
            for (int x = 0; x < initPoints[0].length; x++) {
                rgb[y][x] = Color.HSBtoRGB(
                  (float) ((1.0f - (initPoints[y][x] / delta)) / 3), 1f, 1f);
            }
        }
        return rgb;
    }

    /**
     * Returns the delta value of min and max value of a given matrix[][].
     *
     * @param points
     * @return
     */
    private double getDelta(double[][] points) {
        double delta = 0.0;
        int i = 0;
        double[] singelArray = new double[points.length * points[0].length];
        for (int u = 0; u < points.length; u++) {
            for (int k = 0; k < points[0].length; k++) {
                singelArray[i] = points[u][k];
                i++;
            }
        }
        Arrays.sort(singelArray);
        delta = singelArray[singelArray.length - 1] - singelArray[0];

        return delta;
    }

    @Override
    public HSVColorRampAuto clone() {
        try {
            return (HSVColorRampAuto) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new InternalError();
        }
    }

    @Override
    public void setClassificationContext(ClassificationContext context) {
    }

}
