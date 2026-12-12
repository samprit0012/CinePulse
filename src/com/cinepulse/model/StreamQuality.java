package com.cinepulse.model;

public enum StreamQuality {
    SD_480P("480p SD", 1),
    HD_1080P("1080p Full HD", 2),
    UHD_4K("4K Ultra HD + HDR", 3);

    private final String label;
    private final int rank;

    StreamQuality(String label, int rank) {
        this.label = label;
        this.rank = rank;
    }

    public String getLabel() {
        return label;
    }

    public int getRank() {
        return rank;
    }

    @Override
    public String toString() {
        return label;
    }
}
