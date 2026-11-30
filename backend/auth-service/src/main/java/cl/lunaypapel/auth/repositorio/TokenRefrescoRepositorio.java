package cl.lunaypapel.auth.repositorio;

import cl.lunaypapel.auth.modelo.TokenRefresco;
import java.time.Instant;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TokenRefrescoRepositorio extends JpaRepository<TokenRefresco, Long> {
    Optional<TokenRefresco> findByHash(String hash);

    @Modifying
    @Query("update TokenRefresco t set t.revocadoEn = :ahora, t.rotado = false "
            + "where t.usuario.id = :usuarioId and (t.revocadoEn is null or t.rotado = true)")
    void revocarTodos(@Param("usuarioId") Long usuarioId, @Param("ahora") Instant ahora);

    @Modifying
    @Query("delete from TokenRefresco t where t.usuario.id = :usuarioId")
    void borrarDeUsuario(@Param("usuarioId") Long usuarioId);
}
