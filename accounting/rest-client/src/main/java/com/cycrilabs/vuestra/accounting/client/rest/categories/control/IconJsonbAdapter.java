package com.cycrilabs.vuestra.accounting.client.rest.categories.control;

import jakarta.json.bind.adapter.JsonbAdapter;

import com.cycrilabs.vuestra.accounting.api.categories.entity.Icon;

public class IconJsonbAdapter implements JsonbAdapter<Icon, String> {
    @Override
    public String adaptToJson(final Icon icon) {
        return icon.getValue();
    }

    @Override
    public Icon adaptFromJson(final String value) {
        return Icon.fromValue(value);
    }
}
