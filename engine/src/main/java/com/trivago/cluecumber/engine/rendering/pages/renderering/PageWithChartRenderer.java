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
package com.trivago.cluecumber.engine.rendering.pages.renderering;

import com.trivago.cluecumber.engine.rendering.pages.charts.ChartJsonConverter;
import com.trivago.cluecumber.engine.rendering.pages.charts.pojos.Chart;
import com.trivago.cluecumber.engine.rendering.pages.pojos.ResultCount;

import javax.inject.Inject;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;


/**
 * The renderer for pages with charts.
 */
public class PageWithChartRenderer extends PageRenderer {

    static final int CHART_TOP_ITEMS_THRESHOLD = 30;
    static final int CHART_TOP_ITEMS = 20;

    private final ChartJsonConverter chartJsonConverter;

    /**
     * Constructor for dependency injection.
     *
     * @param chartJsonConverter The {@link ChartJsonConverter} instance.
     */
    @Inject
    public PageWithChartRenderer(final ChartJsonConverter chartJsonConverter) {
        this.chartJsonConverter = chartJsonConverter;
    }

    /**
     * Convert a chart object to a JSON string representation.
     *
     * @param chart The {@link Chart} instance.
     * @return The JSON string.
     */
    String convertChartToJson(final Chart chart) {
        return chartJsonConverter.convertChartToJson(chart);
    }

    /**
     * Check if a chart with this many items should only show the most relevant ones as horizontal bars.
     *
     * @param numberOfItems The total number of chart items.
     * @return true if only the top items should be shown.
     */
    static boolean isTopItemsChart(final int numberOfItems) {
        return numberOfItems > CHART_TOP_ITEMS_THRESHOLD;
    }

    /**
     * Return the chart entries to display. Large collections are reduced to the top items,
     * sorted by failed, then skipped, then total count.
     *
     * @param resultCounts The result counts per item.
     * @param <T>          The item type.
     * @return The entries to display in chart order.
     */
    static <T> List<Map.Entry<T, ResultCount>> selectChartEntries(final Map<T, ResultCount> resultCounts) {
        List<Map.Entry<T, ResultCount>> entries = new ArrayList<>(resultCounts.entrySet());
        if (!isTopItemsChart(entries.size())) {
            return entries;
        }
        entries.sort(Comparator
                .comparingInt((Map.Entry<T, ResultCount> entry) -> entry.getValue().getFailed()).reversed()
                .thenComparing(Comparator.comparingInt(
                        (Map.Entry<T, ResultCount> entry) -> entry.getValue().getSkipped()).reversed())
                .thenComparing(Comparator.comparingInt(
                        (Map.Entry<T, ResultCount> entry) -> entry.getValue().getTotal()).reversed()));
        return new ArrayList<>(entries.subList(0, CHART_TOP_ITEMS));
    }
}
