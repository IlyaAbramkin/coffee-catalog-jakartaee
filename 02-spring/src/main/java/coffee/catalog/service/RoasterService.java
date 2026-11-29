package coffee.catalog.service;

import java.util.List;

import coffee.catalog.model.Roaster;
import coffee.catalog.repository.CoffeeSortRepository;
import coffee.catalog.repository.RoasterRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class RoasterService {
    private final RoasterRepository roasters;
    private final CoffeeSortRepository coffeeSorts;

    public RoasterService(RoasterRepository roasters, CoffeeSortRepository coffeeSorts) {
        this.roasters = roasters;
        this.coffeeSorts = coffeeSorts;
    }

    public List<Roaster> findAll() {
        return roasters.findAllByOrderByNameAscIdAsc();
    }

    public Roaster find(Long id) {
        return id == null ? null : roasters.findById(id).orElse(null);
    }

    @Transactional
    public void save(Roaster roaster) {
        roaster.setName(requiredText(roaster.getName(), "Название"));
        roaster.setCity(requiredText(roaster.getCity(), "Город"));
        roaster.setCountry(requiredText(roaster.getCountry(), "Страна"));

        if (roaster.getFoundedYear() < 1 || roaster.getFoundedYear() > 9999) {
            throw new CatalogException("Укажите год основания от 1 до 9999.");
        }
        if (roaster.getId() != null && !roasters.existsById(roaster.getId())) {
            throw new CatalogException("Обжарщик не найден.");
        }
        roasters.save(roaster);
    }

    @Transactional
    public void delete(Long id) {
        Roaster roaster = find(id);
        if (roaster == null) {
            throw new CatalogException("Обжарщик не найден.");
        }
        if (coffeeSorts.existsByRoasterId(id)) {
            throw new CatalogException("Сначала удалите или перенесите сорта кофе этого обжарщика.");
        }
        roasters.delete(roaster);
    }

    private String requiredText(String value, String field) {
        if (value == null || value.isBlank() || value.strip().length() > 120) {
            throw new CatalogException("В поле «" + field + "» нужно от 1 до 120 символов.");
        }
        return value.strip();
    }
}
