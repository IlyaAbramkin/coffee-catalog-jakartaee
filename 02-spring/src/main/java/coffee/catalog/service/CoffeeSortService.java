package coffee.catalog.service;

import java.math.BigDecimal;
import java.util.List;

import coffee.catalog.model.CoffeeSort;
import coffee.catalog.model.Roaster;
import coffee.catalog.repository.CoffeeSortRepository;
import coffee.catalog.repository.RoasterRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class CoffeeSortService {
    private static final BigDecimal MAX_PRICE = new BigDecimal("99999999.99");

    private final CoffeeSortRepository coffeeSorts;
    private final RoasterRepository roasters;

    public CoffeeSortService(CoffeeSortRepository coffeeSorts, RoasterRepository roasters) {
        this.coffeeSorts = coffeeSorts;
        this.roasters = roasters;
    }

    public List<CoffeeSort> findAll() {
        return coffeeSorts.findAllByOrderByNameAscIdAsc();
    }

    public CoffeeSort find(Long id) {
        return id == null ? null : coffeeSorts.findById(id).orElse(null);
    }

    @Transactional
    public void save(CoffeeSort sort) {
        sort.setName(requiredText(sort.getName(), "Название"));
        sort.setOriginRegion(requiredText(sort.getOriginRegion(), "Регион происхождения"));

        if (sort.getRoastLevel() == null) {
            throw new CatalogException("Выберите степень обжарки.");
        }
        BigDecimal price = sort.getPrice();
        if (price == null || price.signum() < 0 || price.compareTo(MAX_PRICE) > 0
                || price.stripTrailingZeros().scale() > 2) {
            throw new CatalogException("Укажите цену от 0 до 99999999.99 с точностью до копейки.");
        }
        if (sort.getStock() < 0) {
            throw new CatalogException("Остаток на складе должен быть неотрицательным.");
        }

        if (sort.getRoaster() == null || sort.getRoaster().getId() == null) {
            throw new CatalogException("Выберите обжарщика.");
        }
        Roaster roaster = roasters.findById(sort.getRoaster().getId()).orElse(null);
        if (roaster == null) {
            throw new CatalogException("Обжарщик не найден.");
        }
        if (sort.getId() != null && !coffeeSorts.existsById(sort.getId())) {
            throw new CatalogException("Сорт кофе не найден.");
        }
        sort.setRoaster(roaster);
        coffeeSorts.save(sort);
    }

    @Transactional
    public void delete(Long id) {
        CoffeeSort sort = find(id);
        if (sort == null) {
            throw new CatalogException("Сорт кофе не найден.");
        }
        coffeeSorts.delete(sort);
    }

    private String requiredText(String value, String field) {
        if (value == null || value.isBlank() || value.strip().length() > 120) {
            throw new CatalogException("В поле «" + field + "» нужно от 1 до 120 символов.");
        }
        return value.strip();
    }
}
