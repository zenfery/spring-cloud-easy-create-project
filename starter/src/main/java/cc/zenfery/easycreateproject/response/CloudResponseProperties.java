package cc.zenfery.easycreateproject.response;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.ArrayList;
import java.util.List;

/**
 * 响应格式化配置。
 *
 * <p>支持配置跳过响应格式化的路径（exclude-paths），用 Spring {@link org.springframework.util.AntPathMatcher}
 * 通配匹配；内置默认跳过 actuator / springdoc / webjars 等端点，可通过 {@link #includeDefaultExcludes}
 * 关闭，用户配置在其基础上追加。
 */
@Getter
@Setter
@ConfigurationProperties(prefix = "easycreateproject.response")
public class CloudResponseProperties {

    // 内置默认跳过路径（actuator / springdoc / webjars）
    static final List<String> DEFAULT_EXCLUDES = List.of(
            "/actuator/**",
            "/v3/api-docs/**",
            "/swagger-ui/**",
            "/swagger-resources/**",
            "/webjars/**"
    );

    /**
     * 是否启用响应格式化，默认 true。
     * （实际开关由 {@code @ConditionalOnProperty(name="easycreateproject.response.enabled")} 控制，
     * 此字段仅用于占位与元数据。）
     */
    private boolean enabled = true;

    /**
     * 用户追加的跳过路径，逗号分隔的 Ant 通配表达式，例如 {@code /api/raw/**,/v3/export/**}。
     * 默认空。
     */
    private String excludePaths = "";

    /**
     * 是否启用内置默认跳过路径（actuator / springdoc / webjars），默认 true。
     * 设为 false 则只用 {@link #excludePaths}。
     */
    private boolean includeDefaultExcludes = true;

    /**
     * 计算最终生效的跳过路径列表：内置默认（若启用）+ 用户配置。
     */
    public List<String> resolveExcludePaths() {
        List<String> result = new ArrayList<>();
        if (includeDefaultExcludes) {
            result.addAll(DEFAULT_EXCLUDES);
        }
        if (excludePaths != null && !excludePaths.isBlank()) {
            for (String p : excludePaths.split(",")) {
                String trimmed = p.trim();
                if (!trimmed.isEmpty()) {
                    result.add(trimmed);
                }
            }
        }
        return result;
    }
}
