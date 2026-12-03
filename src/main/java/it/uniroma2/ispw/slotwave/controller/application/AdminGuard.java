package it.uniroma2.ispw.slotwave.controller.application;

import it.uniroma2.ispw.slotwave.bean.UserBean;
import it.uniroma2.ispw.slotwave.dao.DAOFactory;
import it.uniroma2.ispw.slotwave.exception.AuthenticationException;
import it.uniroma2.ispw.slotwave.exception.NotFoundException;
import it.uniroma2.ispw.slotwave.model.Resource;

final class AdminGuard {
    private final DAOFactory factory;

    AdminGuard(DAOFactory factory) {
        this.factory = factory;
    }

    static void requireAdmin(UserBean user) throws AuthenticationException {
        if (user == null || !user.admin() || user.tenantId() == null) {
            throw new AuthenticationException("Funzione riservata agli admin del Tenant");
        }
    }

    Resource ownedResource(UserBean admin, String resourceId) throws AuthenticationException, NotFoundException {
        requireAdmin(admin);
        Resource resource = factory.getResourceDAO().findById(resourceId)
                .orElseThrow(() -> new NotFoundException("Risorsa non trovata: " + resourceId));
        if (!resource.getTenantId().equals(admin.tenantId())) {
            throw new AuthenticationException("La risorsa appartiene a un altro Tenant");
        }
        return resource;
    }
}
