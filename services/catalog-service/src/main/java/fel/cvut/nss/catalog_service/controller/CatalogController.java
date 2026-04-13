package fel.cvut.nss.catalog_service.controller;

import fel.cvut.nss.catalog_service.Model.BoardGame;
import fel.cvut.nss.catalog_service.Model.Category;
import fel.cvut.nss.catalog_service.dto.BoardGameRequestDTO;
import fel.cvut.nss.catalog_service.dto.BoardGameResponseDTO;
import fel.cvut.nss.catalog_service.Model.Category;
import fel.cvut.nss.catalog_service.dto.CategoryDTO;
import fel.cvut.nss.catalog_service.response.ResponseWrapper;
import fel.cvut.nss.catalog_service.service.CatalogService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/catalog")
public class CatalogController {

    CatalogService catalogService;

     public CatalogController(CatalogService catalogService) {
        this.catalogService = catalogService;
    }

    @PostMapping("/categories")
    public ResponseEntity<Map<String, Object>> addNewCategory(@RequestBody CategoryDTO dto) {
        Category createdCategory = catalogService.addCategory(dto.name());

        ResponseWrapper wrapper = new ResponseWrapper();
        wrapper.setData(createdCategory);

        return new ResponseEntity<>(wrapper.getResponse(), HttpStatus.CREATED);
    }

    @PostMapping("/board-games")
    public ResponseEntity<Map<String, Object>> addBoardGame(@RequestBody BoardGameRequestDTO dto) {
        BoardGame savedGame = catalogService.addBoardGame(dto);
        BoardGameResponseDTO responseData = BoardGameResponseDTO.fromEntity(savedGame);

        ResponseWrapper wrapper = new ResponseWrapper();
        wrapper.setData(responseData);

        return new ResponseEntity<>(wrapper.getResponse(), HttpStatus.CREATED);
    }

}
