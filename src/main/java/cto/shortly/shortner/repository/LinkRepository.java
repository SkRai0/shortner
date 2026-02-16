package cto.shortly.shortner.repository;

import cto.shortly.shortner.model.Link;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LinkRepository extends JpaRepository<Link, Long> {
	Optional<Link> findByAliasAndActiveTrue(String alias);

	boolean existsByAlias(String alias);
}
