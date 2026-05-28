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
import texture.classification.context.HSVColorRampContext;

import java.awt.*;

/**
 * Implementation of colorramp classification strategy. Uses the whole color
 * spectrum.
 */
public class HSVColorRamp360 extends Classification
  implements ClassificationStrategy, Cloneable {

    private double lowerBound;
    private double upperBound;

    HSVColorRampContext context;

    @Override
    public int[][] colorRamp(double[][] initPoints) {

        double delta = upperBound - lowerBound;

        int[][] rgb = new int[initPoints.length][initPoints[0].length];
        for (int y = 0; y < initPoints.length; y++) {
            for (int x = 0; x < initPoints[0].length; x++) {
                rgb[y][x] = Color.HSBtoRGB(
                  (float) ((1.0f - (initPoints[y][x] / delta))), 1f, 1f);
            }
        }
        return rgb;
    }

    @Override
    public HSVColorRamp360 clone() {
        try {
            return (HSVColorRamp360) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new InternalError();
        }
    }

    public double getLowerBound() {
        return lowerBound;
    }

    public double getUpperBound() {
        return upperBound;
    }

    public void setLowerBound(int lowerBound) {
        this.lowerBound = lowerBound;
    }

    public void setUpperBound(int upperBound) {
        this.upperBound = upperBound;
    }

    @Override
    public void setClassificationContext(ClassificationContext context) {
        this.context = (HSVColorRampContext) context;
        this.init();
    }

    private void init() {
        this.lowerBound = context.getLowerBound();
        this.upperBound = context.getUpperBound();
    }

}
