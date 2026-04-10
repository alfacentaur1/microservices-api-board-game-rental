package fel.cvut.nss.catalog_service.service;

import fel.cvut.nss.catalog_service.repository.BoardGameRepository;
import fel.cvut.nss.catalog_service.repository.CategoryRepository;
import org.springframework.stereotype.Service;

@Service
public class CatalogService {
    private final BoardGameRepository boardGameRepository;
    private final CategoryRepository categoryRepository;

    public CatalogService(BoardGameRepository bgRepo, CategoryRepository catRepo) {
        this.boardGameRepository = bgRepo;
        this.categoryRepository = catRepo;
    }
}
