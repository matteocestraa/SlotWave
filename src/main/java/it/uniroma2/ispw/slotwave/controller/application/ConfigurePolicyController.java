package it.uniroma2.ispw.slotwave.controller.application;

import it.uniroma2.ispw.slotwave.bean.PolicyBean;
import it.uniroma2.ispw.slotwave.bean.UnassignedLogBean;
import it.uniroma2.ispw.slotwave.bean.UserBean;
import it.uniroma2.ispw.slotwave.config.AppContext;
import it.uniroma2.ispw.slotwave.dao.DAOFactory;
import it.uniroma2.ispw.slotwave.exception.AuthenticationException;
import it.uniroma2.ispw.slotwave.exception.InvalidInputException;
import it.uniroma2.ispw.slotwave.exception.NotFoundException;
import it.uniroma2.ispw.slotwave.model.Resource;
import it.uniroma2.ispw.slotwave.model.Slot;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public class ConfigurePolicyController {
    private final DAOFactory factory = AppContext.get().getDaoFactory();
    private final AdminGuard guard = new AdminGuard(factory);
    private final BeanMapper mapper = new BeanMapper(factory);

    public PolicyBean getPolicy(UserBean admin, String resourceId) throws AuthenticationException, NotFoundException {
        Resource resource = guard.ownedResource(admin, resourceId);
        PolicyBean bean = new PolicyBean();
        try {
            bean.setResourceId(resource.getId());
            bean.setPolicyType(resource.getPolicyType());
            bean.setConfirmationWindowMinutes(resource.getConfirmationWindowMinutes());
        } catch (InvalidInputException e) {
            throw new IllegalStateException("Stored policy is not valid for resource " + resourceId, e);
        }
        return bean;
    }

    public void savePolicy(UserBean admin, PolicyBean policy) throws AuthenticationException, NotFoundException {
        Resource resource = guard.ownedResource(admin, policy.getResourceId());
        resource.configurePolicy(policy.getPolicyType(), policy.getConfirmationWindowMinutes());
        factory.getResourceDAO().save(resource);
    }

    public List<UnassignedLogBean> listUnassigned(UserBean admin) throws AuthenticationException {
        AdminGuard.requireAdmin(admin);
        return factory.getUnassignedSlotLogDAO().findByTenant(admin.tenantId()).stream()
                .map(l -> {
                    Optional<Slot> slot = factory.getSlotDAO().findById(l.getSlotId());
                    String name = slot.map(s -> mapper.resourceName(s.getResourceId())).orElse("?");
                    LocalDateTime start = slot.map(Slot::getStart).orElse(null);
                    return new UnassignedLogBean(name, start, l.getLoggedAt(), l.getReason());
                })
                .toList();
    }
}
