package org.bsdevelopment.soul_harvest.blocks.entity.base;

import org.bsdevelopment.soul_harvest.component.FilterSettings;

public interface IFilterable {
    FilterSettings copyFilterSettings();

    void applyFilterSettings(FilterSettings settings);
}
