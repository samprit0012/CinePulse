package com.cinepulse.model.media;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class StoryNode {
    private final String nodeId;
    private final String sceneTitle;
    private final String narrativeText;
    private final boolean endingNode;
    private final List<StoryChoice> choices;

    public StoryNode(String nodeId, String sceneTitle, String narrativeText, boolean endingNode, List<StoryChoice> choices) {
        this.nodeId = nodeId;
        this.sceneTitle = sceneTitle;
        this.narrativeText = narrativeText;
        this.endingNode = endingNode;
        this.choices = new ArrayList<>(choices == null ? Collections.emptyList() : choices);
    }

    public String getNodeId() {
        return nodeId;
    }

    public String getSceneTitle() {
        return sceneTitle;
    }

    public String getNarrativeText() {
        return narrativeText;
    }

    public boolean isEndingNode() {
        return endingNode;
    }

    public List<StoryChoice> getChoices() {
        return Collections.unmodifiableList(choices);
    }
}
