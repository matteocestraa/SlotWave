package it.uniroma2.ispw.slotwave.controller.application;

import it.uniroma2.ispw.slotwave.bean.SlotBean;
import it.uniroma2.ispw.slotwave.bean.UserBean;
import it.uniroma2.ispw.slotwave.dao.DAOFactory;
import it.uniroma2.ispw.slotwave.exception.NotFoundException;
import it.uniroma2.ispw.slotwave.model.Resource;
import it.uniroma2.ispw.slotwave.model.Slot;
import it.uniroma2.ispw.slotwave.model.User;

final class BeanMapper {
    private final DAOFactory factory;
    private final SlotAvailability availability;

    BeanMapper(DAOFactory factory) {
        this.factory = factory;
        this.availability = new SlotAvailability(factory);
    }

    static UserBean toBean(User u) {
        return new UserBean(u.getId(), u.getEmail(), u.getFullName(), u.isAdmin(), u.getTenantId());
    }

    SlotBean toBean(Slot s) {
        return new SlotBean(s.getId(), s.getResourceId(), resourceName(s.getResourceId()), s.getStart(), s.getEnd(),
                s.getCapacity(), availability.residual(s), availability.waiting(s));
    }

    String resourceName(String resourceId) {
        return factory.getResourceDAO().findById(resourceId).map(Resource::getName).orElse("?");
    }

    Slot slot(String slotId) throws NotFoundException {
        return factory.getSlotDAO().findById(slotId).orElseThrow(() -> new NotFoundException("Slot non trovato: " + slotId));
    }

    Resource resource(String resourceId) throws NotFoundException {
        return factory.getResourceDAO().findById(resourceId)
                .orElseThrow(() -> new NotFoundException("Risorsa non trovata: " + resourceId));
    }
}
