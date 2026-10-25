package com.cycrilabs.vuestra.accounting.api.categories.entity;

import lombok.Getter;

@Getter
public enum Icon {
    // default icon of categories created without choosing one
    CATEGORY("category"),
    AIRPORT_SHUTTLE("airport_shuttle"),
    ATTACH_MONEY("attach_money"),
    AMBULANCE("ambulance"),
    NUTRITION("nutrition"),
    LICENSE("license"),
    CHILD_CARE("child_care"),
    BATTERY_VERY_LOW("battery_very_low"),
    LIGHTBULB("lightbulb"),
    SINGLE_BED("single_bed"),
    SPORTS_BAR("sports_bar"),
    BLUETOOTH("bluetooth"),
    BOOK("book"),
    TRIP("trip"),
    DOMAIN("domain"),
    CREDIT_CARD("credit_card"),
    PHOTO_CAMERA("photo_camera"),
    FORK_SPOON("fork_spoon"),
    STOCKPOT("stockpot"),
    COOKIE("cookie"),
    CASINO("casino"),
    THEATER_COMEDY("theater_comedy"),
    SOUND_DETECTION_DOG_BARKING("sound_detection_dog_barking"),
    TOOLS_POWER_DRILL("tools_power_drill"),
    PIANO("piano"),
    EXERCISE("exercise"),
    SPORTS_ESPORTS("sports_esports"),
    SCHOOL("school"),
    HOUSE("house"),
    VOLUNTEER_ACTIVISM("volunteer_activism"),
    ICECREAM("icecream"),
    PHONE("phone"),
    SAVINGS("savings"),
    PILL("pill"),
    LOCAL_PIZZA("local_pizza"),
    PRINTER("printer"),
    EXTENSION("extension"),
    MILITARY_TECH("military_tech"),
    SHOPPING_CART("shopping_cart"),
    HEALTH_AND_SAFETY("health_and_safety"),
    CONFIRMATION_NUMBER("confirmation_number"),
    FOREST("forest"),
    TRAVEL("travel");

    private final String value;

    Icon(final String value) {
        this.value = value;
    }

    public static Icon fromValue(final String value) {
        for (final Icon icon : Icon.values()) {
            if (icon.getValue().equalsIgnoreCase(value)) {
                return icon;
            }
        }
        throw new IllegalArgumentException("Unknown icon value: " + value);
    }
}
