package webchat.libmanagementproject.store.sql;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import reactor.util.annotation.NonNull;
import webchat.libmanagementproject.entities.UserContext;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserDataRepository extends JpaRepository<UserContext, UUID> {

    boolean existsByUsername(String username);

    boolean existsById(@NonNull UUID id);

    boolean existsByEmail(@NonNull String email);

    UserContext getUserContextByEmail(@NonNull String email);

    UserContext getUserContextByUsername(@NonNull String username);

    UserContext getUserContextById(@NonNull UUID id);


    UserContext findByUsername(String username);

    List<UserContext> findByUsernameContainingIgnoreCase(String username);

    //----------------------------------------------------------------------------------------------





}
