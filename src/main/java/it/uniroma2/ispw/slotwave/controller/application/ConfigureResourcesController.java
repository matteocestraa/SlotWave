package it.uniroma2.ispw.slotwave.controller.application;

import it.uniroma2.ispw.slotwave.bean.NewResourceBean;
import it.uniroma2.ispw.slotwave.bean.NewSlotBean;
import it.uniroma2.ispw.slotwave.bean.ResourceBean;
import it.uniroma2.ispw.slotwave.bean.SlotBean;
import it.uniroma2.ispw.slotwave.bean.UserBean;
import it.uniroma2.ispw.slotwave.config.AppContext;
import it.uniroma2.ispw.slotwave.dao.DAOFactory;
import it.uniroma2.ispw.slotwave.exception.AuthenticationException;
import it.uniroma2.ispw.slotwave.exception.InvalidInputException;
import it.uniroma2.ispw.slotwave.exception.NotFoundException;
import it.uniroma2.ispw.slotwave.model.PolicyType;
import it.uniroma2.ispw.slotwave.model.Resource;
import it.uniroma2.ispw.slotwave.model.Slot;
import it.uniroma2.ispw.slotwave.model.Tenant;
import it.uniroma2.ispw.slotwave.util.Ids;

import java.time.LocalDateTime;
import java.util.List;

public class ConfigureResourcesController {
    private final DAOFactory factory = AppContext.get().getDaoFactory();
    private final AdminGuard guard = new AdminGuard(factory);
    private final BeanMapper mapper = new BeanMapper(factory);

    public List<ResourceBean> listResources(UserBean admin) throws AuthenticationException {
        AdminGuard.requireAdmin(admin);
        String tenantName = factory.getTenantDAO().findById(admin.tenantId()).map(Tenant::getName).orElse("?");
        return factory.getResourceDAO().findByTenant(admin.tenantId()).stream()
                .map(r -> new ResourceBean(r.getId(), r.getName(), r.getType(), tenantName, r.getPolicyType().getLabel()))
                .toList();
    }

    public String createResource(UserBean admin, NewResourceBean data) throws AuthenticationException {
        AdminGuard.requireAdmin(admin);
        Resource resource = new Resource(Ids.newId(), admin.tenantId(), data.getName(), data.getType(), PolicyType.FIFO,
                Resource.DEFAULT_CONFIRMATION_MINUTES);
        factory.getResourceDAO().save(resource);
        return resource.getId();
    }

    public String createSlot(UserBean admin, NewSlotBean data) throws AuthenticationException, NotFoundException, InvalidInputException {
        Resource resource = guard.ownedResource(admin, data.getResourceId());
        LocalDateTime start = data.getDate().atTime(data.getStartTime());
        LocalDateTime end = data.getDate().atTime(data.getEndTime());
        if (!start.isAfter(LocalDateTime.now(AppContext.get().getClock()))) {
            throw new InvalidInputException("Un nuovo slot deve iniziare nel futuro");
        }
        boolean overlaps = factory.getSlotDAO().findByResource(resource.getId()).stream()
                .anyMatch(s -> s.getStart().isBefore(end) && start.isBefore(s.getEnd()));
        if (overlaps) {
            throw new InvalidInputException("Lo slot si sovrappone a uno slot esistente della stessa risorsa");
        }
        Slot slot = new Slot(Ids.newId(), resource.getId(), start, end, data.getCapacity());
        factory.getSlotDAO().save(slot);
        return slot.getId();
    }

    public List<SlotBean> listUpcomingSlots(UserBean admin, String resourceId) throws AuthenticationException, NotFoundException {
        guard.ownedResource(admin, resourceId);
        LocalDateTime now = LocalDateTime.now(AppContext.get().getClock());
        return factory.getSlotDAO().findByResource(resourceId).stream()
                .filter(s -> s.getEnd().isAfter(now))
                .map(mapper::toBean)
                .toList();
    }
}
