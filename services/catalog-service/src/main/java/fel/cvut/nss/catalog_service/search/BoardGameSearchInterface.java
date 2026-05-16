package fel.cvut.nss.catalog_service.search;

import fel.cvut.nss.catalog_service.dto.BoardGameSearchDTO;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * Contract for board game search operations backed by search storage.
 * Supports multiple query types: by category, name, manufacturer, and price range.
 */
public interface BoardGameSearchInterface {

	/**
	 * Creates or updates one searchable board game record.
	 *
	 * @param dto payload to be indexed in search storage
	 */
	void save(BoardGameSearchDTO dto);

	/**
	 * Finds one searchable board game by its identifier.
	 *
	 * @param id board game identifier
	 * @return matching record when present
	 */
	Optional<BoardGameSearchDTO> findById(Long id);

	/**
	 * Finds searchable board games that belong to a category.
	 *
	 * @param category category name
	 * @return list of matching searchable records
	 */
	List<BoardGameSearchDTO> findByCategories(String category);

	/**
	 * Finds searchable board games by name (full-text search).
	 *
	 * @param name board game name (partial match supported)
	 * @return list of matching searchable records
	 */
	List<BoardGameSearchDTO> findByName(String name);

	/**
	 * Finds searchable board games by manufacturer.
	 *
	 * @param manufacturer manufacturer name
	 * @return list of matching searchable records
	 */
	List<BoardGameSearchDTO> findByManufacturer(String manufacturer);

	/**
	 * Finds searchable board games within a price range.
	 *
	 * @param minPrice minimum price (inclusive)
	 * @param maxPrice maximum price (inclusive)
	 * @return list of matching searchable records
	 */
	List<BoardGameSearchDTO> findByPriceRange(BigDecimal minPrice, BigDecimal maxPrice);
}
