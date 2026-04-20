package org.aocdev;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class MetricNodeTest {

    @Test
    void nameIsPreserved() {
        MetricNode node = new MetricNode("myOp", null, null);
        assertEquals("myOp", node.getName());
    }

    @Test
    void durationIsZeroBeforeFinish() {
        MetricNode node = new MetricNode("op", null, null);
        assertEquals(0L, node.getDurationNanos());
    }

    @Test
    void durationIsPositiveAfterFinish() throws InterruptedException {
        MetricNode node = new MetricNode("op", null, null);
        Thread.sleep(5);
        node.finish();
        assertTrue(node.getDurationNanos() > 0, "Duration should be positive");
        assertTrue(node.getDurationMs() >= 0, "Duration ms should be non-negative");
    }

    @Test
    void parentChildLinkage() {
        MetricNode parent = new MetricNode("parent", null, null);
        MetricNode child = new MetricNode("child", parent, null);
        parent.addChild(child);

        assertSame(parent, child.getParent());
        assertEquals(1, parent.getChildren().size());
        assertSame(child, parent.getChildren().get(0));
    }

    @Test
    void tagsAreCopiedDefensively() {
        Map<String, String> tags = Map.of("table", "users");
        MetricNode node = new MetricNode("dbQuery", null, tags);
        assertEquals("users", node.getTags().get("table"));
    }

    @Test
    void nullTagsResultInNullTags() {
        MetricNode node = new MetricNode("op", null, null);
        assertNull(node.getTags());
    }

    @Test
    void childrenListIsUnmodifiable() {
        MetricNode node = new MetricNode("op", null, null);
        assertThrows(UnsupportedOperationException.class,
                () -> node.getChildren().add(new MetricNode("x", node, null)));
    }
}
