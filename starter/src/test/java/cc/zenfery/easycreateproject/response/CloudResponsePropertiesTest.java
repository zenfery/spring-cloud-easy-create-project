package cc.zenfery.easycreateproject.response;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CloudResponsePropertiesTest {

    @Test
    void defaultExcludes_onlyBuiltIn() {
        CloudResponseProperties p = new CloudResponseProperties();
        List<String> paths = p.resolveExcludePaths();
        assertEquals(CloudResponseProperties.DEFAULT_EXCLUDES.size(), paths.size());
        assertTrue(paths.containsAll(CloudResponseProperties.DEFAULT_EXCLUDES));
    }

    @Test
    void disableDefaultExcludes_onlyUserPaths() {
        CloudResponseProperties p = new CloudResponseProperties();
        p.setIncludeDefaultExcludes(false);
        p.setExcludePaths("/api/raw/**,/v3/export/**");
        List<String> paths = p.resolveExcludePaths();
        assertEquals(List.of("/api/raw/**", "/v3/export/**"), paths);
    }

    @Test
    void defaultExcludesPlusUserPaths_appended() {
        CloudResponseProperties p = new CloudResponseProperties();
        // includeDefaultExcludes 默认 true
        p.setExcludePaths("/api/raw/**");
        List<String> paths = p.resolveExcludePaths();
        assertEquals(CloudResponseProperties.DEFAULT_EXCLUDES.size() + 1, paths.size());
        assertTrue(paths.contains("/api/raw/**"));
        assertTrue(paths.containsAll(CloudResponseProperties.DEFAULT_EXCLUDES));
    }

    @Test
    void excludePaths_withSpacesAndEmptySegments_trimmed() {
        CloudResponseProperties p = new CloudResponseProperties();
        p.setIncludeDefaultExcludes(false);
        p.setExcludePaths(" /a/** , ,/b/** ");
        List<String> paths = p.resolveExcludePaths();
        assertEquals(List.of("/a/**", "/b/**"), paths);
    }

    @Test
    void nullOrBlankExcludePaths_noUserPaths() {
        CloudResponseProperties p = new CloudResponseProperties();
        p.setIncludeDefaultExcludes(false);
        p.setExcludePaths(null);
        assertTrue(p.resolveExcludePaths().isEmpty());

        p.setExcludePaths("");
        assertTrue(p.resolveExcludePaths().isEmpty());

        p.setExcludePaths("   ");
        assertTrue(p.resolveExcludePaths().isEmpty());
    }
}
