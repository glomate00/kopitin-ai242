package ua.opnu.labwork2.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ua.opnu.labwork2.dto.request.ProductCreateRequest;
import ua.opnu.labwork2.dto.request.ProductUpdateRequest;
import ua.opnu.labwork2.dto.response.ProductResponse;
import ua.opnu.labwork2.entity.Product;
import ua.opnu.labwork2.exception.ResourceNotFoundException;
import ua.opnu.labwork2.mapper.EntityMapper;
import ua.opnu.labwork2.repository.ProductRepository;

import java.util.List;

@Service
@Transactional
public class ProductService {

    private final ProductRepository productRepository;
    private final EntityMapper mapper;

    public ProductService(ProductRepository productRepository, EntityMapper mapper) {
        this.productRepository = productRepository;
        this.mapper = mapper;
    }

    public ProductResponse create(ProductCreateRequest request) {
        Product product = new Product(
            request.getName().strip(),
            request.getDescription().strip(),
            request.getWeight()
        );
        return mapper.toProductResponse(productRepository.save(product));
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> findAll() {
        return productRepository.findAll().stream()
            .map(mapper::toProductResponse).toList();
    }

    @Transactional(readOnly = true)
    public ProductResponse findById(Long id) {
        return mapper.toProductResponse(getProductOrThrow(id));
    }

    public ProductResponse update(Long id, ProductUpdateRequest request) {
        Product existing = getProductOrThrow(id);
        existing.setName(request.getName().strip());
        existing.setDescription(request.getDescription().strip());
        existing.setWeight(request.getWeight());
        return mapper.toProductResponse(productRepository.save(existing));
    }

    public void delete(Long id) {
        Product product = getProductOrThrow(id);
        productRepository.delete(product);
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> findByOrderId(Long orderId) {
        return productRepository.findByOrderId(orderId).stream()
            .map(mapper::toProductResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> search(String query) {
        return productRepository.searchByQuery(query).stream()
            .map(mapper::toProductResponse).toList();
    }

    // ── Helpers ──────────────────────────────────────────────
    public Product getProductOrThrow(Long id) {
        return productRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Товар", id));
    }
}
