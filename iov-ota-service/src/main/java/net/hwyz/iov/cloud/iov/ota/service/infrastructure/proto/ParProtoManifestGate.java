package net.hwyz.iov.cloud.iov.ota.service.infrastructure.proto;

import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * PAR-PROTO Manifest 构建期门禁（CR-026 修复：把 fail-closed 校验左移到构建阶段）
 *
 * <p>由 iov-ota-service/pom.xml 的 exec-maven-plugin 绑定在 {@code process-classes} 执行，
 * 复用与启动时完全相同的 {@link ParProtoReleaseGuard#verify()} 逻辑，因此：
 * <ul>
 *   <li>canonical .proto 源 SHA-256 与 manifest.yaml 漂移 → 构建直接失败，不需要先发布镜像、
 *       再等容器启动失败并回滚；</li>
 *   <li>构建使用 {@code -DskipTests} 跳过单测时依然生效（容器构建即此场景）。</li>
 * </ul>
 *
 * <p>校验失败时提示按 manifest.yaml 头部说明 re-pin，禁止放宽校验绕过。
 *
 * @author hwyz_leo
 */
public final class ParProtoManifestGate {

    private ParProtoManifestGate() {
    }

    public static void main(String[] args) {
        try {
            new ParProtoReleaseGuard(new ObjectMapper()).verify();
            System.out.println("[PAR-PROTO gate] 构建期校验通过：canonical .proto 源与 registry 与 manifest 一致");
        } catch (RuntimeException e) {
            System.err.println("[PAR-PROTO gate] 构建期 fail-closed 校验失败：" + e.getMessage());
            System.err.println("[PAR-PROTO gate] 若上游 PAR-PROTO 制品确有变更，请按 par-proto/manifest.yaml 头部"
                    + "说明 re-pin 三个 SHA-256 并同步 pom 的 proto.*.version，禁止放宽校验绕过。");
            throw e;
        }
    }
}
