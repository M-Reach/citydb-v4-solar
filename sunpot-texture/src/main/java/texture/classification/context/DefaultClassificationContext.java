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
package texture.classification.context;

import texture.datatypes.ColorClass;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class DefaultClassificationContext extends ClassificationContext {

    private List<ColorClass> colorClasses;
    private double upperBound;
    private double lowerBound;

    public List<ColorClass> getColorClasses() {
        return colorClasses;
    }

    public void setColorClasses(List<ColorClass> colorClasses) {
        this.colorClasses = colorClasses;
    }

    public void addColorClass(ColorClass colorClass) {
        if (colorClasses == null) {
            colorClasses = new ArrayList<ColorClass>();
        }
        this.colorClasses.add(colorClass);
    }

    public ColorClass getColorClass(int i) {
        if (!colorClasses.isEmpty()) {
            return colorClasses.get(i);
        } else {
            return new ColorClass(0, 0, new Color(0, 0, 0));
        }
    }

    public double getUpperBound() {
        return upperBound;
    }

    public void setUpperBound(double upperBound) {
        this.upperBound = upperBound;
    }

    public double getLowerBound() {
        return lowerBound;
    }

    public void setLowerBound(double lowerBound) {
        this.lowerBound = lowerBound;
    }

}
