package com.cinepulse.model.media;

public class StoryChoice {
    private final String label;
    private final String nextNodeId;
    private final String impactNote;

    public StoryChoice(String label, String nextNodeId, String impactNote) {
        this.label = label;
        this.nextNodeId = nextNodeId;
        this.impactNote = impactNote;
    }

    public String getLabel() {
        return label;
    }

    public String getNextNodeId() {
        return nextNodeId;
    }

    public String getImpactNote() {
        return impactNote;
    }
}
