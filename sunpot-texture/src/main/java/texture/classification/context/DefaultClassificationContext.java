/*******************************************************************************
 * IMPORTANT NOTICE: This software is neither free nor Open Source.
 * It has been privately developed and implemented by 
 * @author Bruno Willenborg, <a href=mailto:bruno.willenborg@gmx.de>bruno.willenborg@gmx.de</a>
 * @author Maximilian Sindram, <a href=mailto:master@geotrend.de>master@geotrend.de</a>
 * @author Thomas H. Kolbe, <a href=mailto:tk@acm.org>tk@acm.org</a>
 *
 * The full copyright 2015-2018 of this software is with the authors. 
 * Usage and extension of the software is allowed to licensed users only.
 *
 * The implementation is based on concepts and findings developed
 * at the Chair of Geoinformatics, Technical University of Munich (TUM),
 * all of which have been published in articles and technical reports.
 *******************************************************************************/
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
