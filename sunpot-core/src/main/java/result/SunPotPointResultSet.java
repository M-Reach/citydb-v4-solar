package result;

import java.util.Arrays;

public class SunPotPointResultSet implements Cloneable {

    // private members ----------------------------------------------------------
    private double[] directRadMonths = new double[12];
    private double[] diffuseRadMonths = new double[12];
    private double skyViewFactor = -1;

    // public methods -----------------------------------------------------------

    /**
     * get direct radiation for a given month
     *
     * @param month month 1-12
     * @return direct radiation in [kWh/m²/month] or 0, if month < 1 or > 12
     */
    public double directRadMonth(int month) {
        return directRadMonths[month - 1];
    }

    /**
     * get diffuse radiation for a given month
     *
     * @param month month 1-12
     * @return direct radiation in [kWh/m²/month] or 0, if month < 1 or > 12
     */
    public double diffuseRadMonth(int month) {
        return diffuseRadMonths[month - 1];
    }

    /**
     * get global radiation for a given month
     *
     * @param month month 1-12
     * @return direct radiation in [kWh/m²/month] or 0, if month < 1 or > 12
     */
    public double globalRadMonth(int month) {
        return directRadMonth(month) + diffuseRadMonth(month);
    }

    /**
     * returns direct radiation for a year
     *
     * @return direct radiation in [kWh/m²/year]
     */
    public double directRadYear() {
        double sum = 0;
        for (int i = 0; i < directRadMonths.length; i++) {
            sum += directRadMonths[i];
        }
        return sum;
    }

    /**
     * returns diffuse radiation for a year
     *
     * @return diffuse radiation in [kWh/m²/year]
     */
    public double diffuseRadYear() {
        double sum = 0;
        for (int i = 0; i < diffuseRadMonths.length; i++) {
            sum += diffuseRadMonths[i];
        }
        return sum;
    }

    /**
     * returns global radiation for a year
     *
     * @return global radiation in [kWh/m²/year]
     */
    public double globalRadYear() {
        return directRadYear() + diffuseRadYear();
    }

    /**
     * Returns the portion of the diffuse radiation of the global radiation.
     *
     * @param month month 1-12
     * @return [0.0 - 1.0], in cause of division by zero 0 is returned.
     */
    public double diffuseAmountMonth(int month) {
        if (globalRadMonth(month) == 0.)
            return 0.;
        return diffuseRadMonth(month) / globalRadMonth(month);
    }

    /**
     * Returns the portion of the diffuse radiation of the global radiation.
     *
     * @return [0.0 - 1.0], in cause of division by zero 0 is returned.
     */
    public double diffuseAmountYear() {
        if (globalRadYear() == 0.)
            return 0.;
        return diffuseRadYear() / globalRadYear();
    }

    @Override
    public SunPotPointResultSet clone() {
        SunPotPointResultSet newPointResultSet = new SunPotPointResultSet();
        double[] tmpDiffuseRadMonths = new double[diffuseRadMonths.length];
        System.arraycopy(diffuseRadMonths, 0, tmpDiffuseRadMonths, 0,
          diffuseRadMonths.length);
        newPointResultSet.setDiffuseRadMonths(tmpDiffuseRadMonths);

        double[] tmpDirectRadMonths = new double[directRadMonths.length];
        System.arraycopy(directRadMonths, 0, tmpDirectRadMonths, 0,
          directRadMonths.length);
        newPointResultSet.setDirectRadMonths(tmpDirectRadMonths);
        newPointResultSet.setSkyViewFactor(this.getSkyViewFactor());
        return newPointResultSet;
    }

    /*
     * (non-Javadoc)
     * @see java.lang.Object#toString()
     */
    @Override
    public String toString() {
        return String.format(
          "SunPotPointResultSet [directRadMonths=%s, diffuseRadMonths=%s, skyViewFactor=%s, directRadYear()=%s, diffuseRadYear()=%s, globalRadYear()=%s, diffuseAmountYear()=%s]",
          Arrays.toString(directRadMonths), Arrays.toString(diffuseRadMonths),
          skyViewFactor, directRadYear(), diffuseRadYear(), globalRadYear(),
          diffuseAmountYear());
    }

    // getter --------------------------------------------------------------------
    public double[] getDiffuseRadMonths() {
        return diffuseRadMonths;
    }

    public double[] getDirectRadMonths() {
        return directRadMonths;
    }

    /**
     * Returns the SkyViewFactor of a Point. If unset, -1 is returned.
     *
     * @return The SkyViewFactor of the Point. % [0.0-1.0]
     */
    public double getSkyViewFactor() {
        return skyViewFactor;
    }

    // setter -------------------------------------------------------------------

    /**
     * Set the direct radiation for a given month
     *
     * @param month          month 1-12
     * @param directRadMonth direct radiation in [kWh/m²/month]
     * @return <code>false</code>, if month <=1 or >=12 or direct radiation < 0
     */
    public boolean setDirectRad(int month, double directRadMonth) {
        if (month >= 1 && month <= 12 && directRadMonth >= 0) {
            directRadMonths[month - 1] = directRadMonth;
            return true;
        }
        return false;
    }

    /**
     * Set the diffuse radiation for a given month
     *
     * @param month           month 1-12
     * @param diffuseRadMonth diffuse radiation in [kWh/m²/month]
     * @return <code>false</code>, if month <=1 or >=12 or direct radiation < 0
     */
    public boolean setDiffuseRad(int month, double diffuseRadMonth) {
        if (month >= 1 && month <= 12 && diffuseRadMonth >= 0) {
            diffuseRadMonths[month - 1] = diffuseRadMonth;
            return true;
        }
        return false;
    }

    public void setDirectRadMonths(double[] directRadMonths) {
        this.directRadMonths = directRadMonths;
    }

    public void setDiffuseRadMonths(double[] diffuseRadMonths) {
        this.diffuseRadMonths = diffuseRadMonths;
    }

    public void setSkyViewFactor(double skyViewFactor) {
        if (skyViewFactor >= 0 && skyViewFactor <= 1)
            this.skyViewFactor = skyViewFactor;
    }
}
