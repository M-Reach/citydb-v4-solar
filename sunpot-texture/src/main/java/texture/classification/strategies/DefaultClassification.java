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
import texture.classification.context.DefaultClassificationContext;
import texture.datatypes.ColorClass;

import java.util.List;

/**
 * This is the default classification strategy. Make sure that the colorCLasses
 * list is filled from outside.
 */
public class DefaultClassification extends Classification
  implements ClassificationStrategy {

    DefaultClassificationContext context;

    List<ColorClass> colorClasses;

    @Override
    public int[][] colorRamp(double[][] initPoints) {

        int[][] rgb = new int[initPoints.length][initPoints[0].length];
        for (int y = 0; y < initPoints.length; y++) {
            for (int x = 0; x < initPoints[0].length; x++) {
                for (ColorClass colorClass : colorClasses) {
                    if (initPoints[y][x] < colorClass.getUpperBound()
                      && initPoints[y][x] >= colorClass.getLowerBound()) {
                        rgb[y][x] = colorClass.getColor().getRGB();
                        break;
                    }
                }
            }
        }
        return rgb;
    }

    @Override
    public DefaultClassification clone() {
        try {
            return (DefaultClassification) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new InternalError();
        }
    }

    @Override
    public void setClassificationContext(ClassificationContext context) {
        this.context = (DefaultClassificationContext) context;
        this.init();
    }

    private void init() {
        this.colorClasses = context.getColorClasses();
    }
}
