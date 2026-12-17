/*
 * Copyright 2023 trivago N.V.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *    http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.trivago.cluecumber.engine.rendering.pages.charts;

import com.trivago.cluecumber.engine.constants.ChartConfiguration;
import com.trivago.cluecumber.engine.constants.Status;
import com.trivago.cluecumber.engine.rendering.pages.charts.pojos.Axis;
import com.trivago.cluecumber.engine.rendering.pages.charts.pojos.Chart;
import com.trivago.cluecumber.engine.rendering.pages.charts.pojos.Data;
import com.trivago.cluecumber.engine.rendering.pages.charts.pojos.Dataset;
import com.trivago.cluecumber.engine.rendering.pages.charts.pojos.Options;
import com.trivago.cluecumber.engine.rendering.pages.charts.pojos.ScaleLabel;
import com.trivago.cluecumber.engine.rendering.pages.charts.pojos.Scales;
import com.trivago.cluecumber.engine.rendering.pages.charts.pojos.Ticks;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * The builder class for stacked bar charts.
 */
public class StackedBarChartBuilder {
    private final ChartConfiguration chartConfiguration;
    private final List<Dataset> datasets = new ArrayList<>();
    private List<String> labels;
    private String xAxisLabel;
    private String yAxisLabel;
    private float yAxisStepSize = 1f;
    private boolean stacked = true;
    private boolean horizontal = false;

    /**
     * The builder for this chart.
     *
     * @param chartConfiguration The {@link ChartConfiguration} instance.
     */
    public StackedBarChartBuilder(final ChartConfiguration chartConfiguration) {
        this.chartConfiguration = chartConfiguration;
    }

    /**
     * Add values of a specific status to the chart.
     *
     * @param values The list of values.
     * @param status The {@link Status} enum that these values belong to.
     * @return The {@link StackedBarChartBuilder}.
     */
    public StackedBarChartBuilder addValues(final List<Float> values, final Status status) {
        String color = chartConfiguration.getColorRgbaStringByStatus(status);
        Dataset dataset = new Dataset();
        dataset.setLabel(status.getStatusString());
        dataset.setData(values);
        List<String> colors = new ArrayList<>(Collections.nCopies(values.size(), color));
        dataset.setBackgroundColor(colors);
        datasets.add(dataset);
        return this;
    }

    /**
     * Add labels to this chart.
     *
     * @param labels The list of string labels.
     * @return The {@link StackedBarChartBuilder} instance.
     */
    public StackedBarChartBuilder setLabels(final List<String> labels) {
        this.labels = labels;
        return this;
    }

    /**
     * Set the label for the x axis.
     *
     * @param xAxisLabel The label to use.
     * @return The {@link StackedBarChartBuilder} instance.
     */
    public StackedBarChartBuilder setxAxisLabel(final String xAxisLabel) {
        this.xAxisLabel = xAxisLabel;
        return this;
    }

    /**
     * Set the label for the y axis.
     *
     * @param yAxisLabel The label to use.
     * @return The {@link StackedBarChartBuilder} instance.
     */
    public StackedBarChartBuilder setyAxisLabel(final String yAxisLabel) {
        this.yAxisLabel = yAxisLabel;
        return this;
    }

    /**
     * Set the label for the y axis.
     *
     * @param yAxisStepSize The step size for this axis.
     * @return The {@link StackedBarChartBuilder} instance.
     */
    public StackedBarChartBuilder setyAxisStepSize(final float yAxisStepSize) {
        this.yAxisStepSize = yAxisStepSize;
        return this;
    }

    /**
     * Set if this chart should be stacked.
     *
     * @param stacked true means stacked.
     * @return The {@link StackedBarChartBuilder} instance.
     */
    public StackedBarChartBuilder setStacked(final boolean stacked) {
        this.stacked = stacked;
        return this;
    }

    /**
     * Set if bars should be drawn horizontally with readable category labels on the vertical axis.
     * The x axis label then describes the categories and the y axis label the values, as for vertical bars.
     *
     * @param horizontal true means horizontal bars.
     * @return The {@link StackedBarChartBuilder} instance.
     */
    public StackedBarChartBuilder setHorizontal(final boolean horizontal) {
        this.horizontal = horizontal;
        return this;
    }

    /**
     * Builds the final chart.
     *
     * @return The {@link Chart} instance.
     */
    public Chart build() {
        Chart chart = new Chart();
        chart.setType(ChartConfiguration.Type.bar);

        Data data = new Data();
        data.setLabels(labels);

        for (Dataset dataset : datasets) {
            if (!stacked) {
                dataset.setStack("complete");
            }
        }

        data.setDatasets(datasets);
        chart.setData(data);

        Options options = new Options();
        options.setResponsive(true);
        options.setMaintainAspectRatio(false);
        Scales scales = new Scales();
        Axis categoryAxis = new Axis();
        categoryAxis.setStacked(stacked);
        Ticks categoryTicks = new Ticks();
        categoryTicks.setDisplay(horizontal);
        categoryAxis.setTicks(categoryTicks);
        ScaleLabel categoryTitle = new ScaleLabel();
        categoryTitle.setDisplay(true);
        categoryTitle.setText(xAxisLabel);
        categoryAxis.setTitle(categoryTitle);

        Axis valueAxis = new Axis();
        valueAxis.setStacked(stacked);
        Ticks valueTicks = new Ticks();
        valueTicks.setStepSize(yAxisStepSize);
        valueAxis.setTicks(valueTicks);
        ScaleLabel valueTitle = new ScaleLabel();
        valueTitle.setDisplay(true);
        valueTitle.setText(yAxisLabel);
        valueAxis.setTitle(valueTitle);

        if (horizontal) {
            options.setIndexAxis("y");
            scales.setX(valueAxis);
            scales.setY(categoryAxis);
        } else {
            scales.setX(categoryAxis);
            scales.setY(valueAxis);
        }

        options.setScales(scales);
        chart.setOptions(options);

        return chart;
    }
}
