package re.exam.warehouse;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductService.ProductRepository productRepository;

    @InjectMocks
    private ProductService productService;

    private ProductService.Product testProduct;

    @BeforeEach
    void setUp() {
        testProduct = new ProductService.Product("P001", 100);
    }

    @Test
    @DisplayName("Test 1: Thêm số lượng hợp lệ - Happy Path")
    void updateStock_AddValidQuantity_ReturnsNewStock() {
        when(productRepository.findById("P001")).thenReturn(Optional.of(testProduct));
        when(productRepository.save(any(ProductService.Product.class))).thenReturn(testProduct);

        int newStock = productService.updateStock("P001", 50);

        assertThat(newStock).isEqualTo(150);
        assertThat(testProduct.getStockQuantity()).isEqualTo(150);
        verify(productRepository).findById("P001");
        verify(productRepository).save(testProduct);
    }

    @Test
    @DisplayName("Test 2: Trừ số lượng hợp lệ - Happy Path")
    void updateStock_SubtractValidQuantity_ReturnsNewStock() {
        when(productRepository.findById("P001")).thenReturn(Optional.of(testProduct));
        when(productRepository.save(any(ProductService.Product.class))).thenReturn(testProduct);

        int newStock = productService.updateStock("P001", -30);

        assertThat(newStock).isEqualTo(70);
        verify(productRepository).save(testProduct);
    }

    @Test
    @DisplayName("Test 3: Trừ vượt tồn kho - Unhappy Path")
    void updateStock_SubtractExceedsStock_ThrowsException() {
        when(productRepository.findById("P001")).thenReturn(Optional.of(testProduct));

        assertThatThrownBy(() -> productService.updateStock("P001", -150))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Resulting stock cannot be negative");

        verify(productRepository, never()).save(any(ProductService.Product.class));
    }

    @Test
    @DisplayName("Test 4: Sản phẩm không tồn tại - Unhappy Path")
    void updateStock_ProductNotFound_ThrowsException() {
        when(productRepository.findById("P999")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> productService.updateStock("P999", 10))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Product not found");

        verify(productRepository, never()).save(any(ProductService.Product.class));
    }

    @Test
    @DisplayName("Test 5: Kiểm tra save được gọi đúng sau cập nhật")
    void updateStock_ValidUpdate_SaveIsCalled() {
        when(productRepository.findById("P001")).thenReturn(Optional.of(testProduct));
        when(productRepository.save(any(ProductService.Product.class))).thenReturn(testProduct);

        productService.updateStock("P001", 20);

        verify(productRepository, times(1)).save(testProduct);
        assertThat(testProduct.getStockQuantity()).isEqualTo(120);
    }
}
