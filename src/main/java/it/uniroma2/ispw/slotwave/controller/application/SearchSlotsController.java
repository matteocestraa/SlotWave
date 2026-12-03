package it.uniroma2.ispw.slotwave.controller.application;

import it.uniroma2.ispw.slotwave.bean.ResourceBean;
import it.uniroma2.ispw.slotwave.bean.SearchBean;
import it.uniroma2.ispw.slotwave.bean.SlotBean;
import it.uniroma2.ispw.slotwave.config.AppContext;
import it.uniroma2.ispw.slotwave.dao.DAOFactory;
import it.uniroma2.ispw.slotwave.exception.NotFoundException;
import it.uniroma2.ispw.slotwave.model.Resource;
import it.uniroma2.ispw.slotwave.model.Tenant;

import java.time.LocalDateTime;
import java.util.List;

public class SearchSlotsController {
    private final DAOFactory factory = AppContext.get().getDaoFactory();
    private final BeanMapper mapper = new BeanMapper(factory);

    public List<ResourceBean> listResources() {
        return factory.getResourceDAO().findAll().stream().map(this::toBean).toList();
    }

    public List<SlotBean> searchSlots(SearchBean search) throws NotFoundException {
        mapper.resource(search.getResourceId());
        new WaitlistController().processExpiredOffers();
        LocalDateTime now = LocalDateTime.now(AppContext.get().getClock());
        return factory.getSlotDAO().findByResource(search.getResourceId()).stream()
                .filter(s -> s.getStart().toLocalDate().equals(search.getDate()))
                .filter(s -> !s.hasStarted(now))
                .map(mapper::toBean)
                .toList();
    }

    public SlotBean getSlot(String slotId) throws NotFoundException {
        return mapper.toBean(mapper.slot(slotId));
    }

    private ResourceBean toBean(Resource r) {
        String tenant = factory.getTenantDAO().findById(r.getTenantId()).map(Tenant::getName).orElse("?");
        return new ResourceBean(r.getId(), r.getName(), r.getType(), tenant, r.getPolicyType().getLabel());
    }
}
