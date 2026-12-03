package it.uniroma2.ispw.slotwave.graphic.cli;

import it.uniroma2.ispw.slotwave.bean.NewResourceBean;
import it.uniroma2.ispw.slotwave.bean.NewSlotBean;
import it.uniroma2.ispw.slotwave.bean.PolicyBean;
import it.uniroma2.ispw.slotwave.bean.ResourceBean;
import it.uniroma2.ispw.slotwave.bean.UnassignedLogBean;
import it.uniroma2.ispw.slotwave.bean.UserBean;
import it.uniroma2.ispw.slotwave.controller.application.ConfigurePolicyController;
import it.uniroma2.ispw.slotwave.controller.application.ConfigureResourcesController;
import it.uniroma2.ispw.slotwave.exception.AuthenticationException;
import it.uniroma2.ispw.slotwave.exception.InvalidInputException;
import it.uniroma2.ispw.slotwave.exception.NotFoundException;
import it.uniroma2.ispw.slotwave.model.PolicyType;
import it.uniroma2.ispw.slotwave.util.Formats;

import java.time.LocalTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

public class CliAdminMenu {
    private static final List<String> MENU = List.of("Risorse e slot", "Policy di assegnazione waitlist", "Log posti non assegnati");
    private static final String DASH = " - ";

    private final CliIO io;
    private final UserBean admin;
    private final ConfigureResourcesController resources = new ConfigureResourcesController();
    private final ConfigurePolicyController policies = new ConfigurePolicyController();

    public CliAdminMenu(CliIO io, UserBean admin) {
        this.io = io;
        this.admin = admin;
    }

    public void show() {
        while (true) {
            io.title("Pannello Tenant - " + admin.fullName());
            int choice = io.choose("Scelta (0 = esci):", MENU, s -> s);
            try {
                switch (choice) {
                    case 0 -> resourcesAndSlots();
                    case 1 -> policy();
                    case 2 -> unassignedLog();
                    default -> {
                        return;
                    }
                }
            } catch (AuthenticationException | NotFoundException | InvalidInputException e) {
                io.error(e.getMessage());
            }
        }
    }

    private void resourcesAndSlots() throws AuthenticationException, NotFoundException, InvalidInputException {
        List<String> actions = List.of("Elenca risorse e slot", "Nuova risorsa", "Nuovo slot");
        switch (io.choose("Azione:", actions, s -> s)) {
            case 0 -> listSlots();
            case 1 -> newResource();
            case 2 -> newSlot();
            default -> io.println("Indietro.");
        }
    }

    private void listSlots() throws AuthenticationException, NotFoundException {
        Optional<ResourceBean> r = pickResource();
        if (r.isPresent()) {
            resources.listUpcomingSlots(admin, r.get().id()).forEach(s -> io.println(Formats.window(s.start(), s.end())
                    + "  prenotati " + (s.capacity() - s.residual()) + "/" + s.capacity() + ", in attesa " + s.waitlistSize()));
        }
    }

    private void newResource() throws AuthenticationException, InvalidInputException {
        NewResourceBean bean = new NewResourceBean();
        bean.setName(io.ask("Nome:"));
        bean.setType(io.ask("Tipo (es. Posto biblioteca, Auto a noleggio):"));
        resources.createResource(admin, bean);
        io.println("Risorsa creata con policy FIFO.");
    }

    private void newSlot() throws AuthenticationException, NotFoundException, InvalidInputException {
        Optional<ResourceBean> r = pickResource();
        if (r.isEmpty()) {
            return;
        }
        NewSlotBean bean = new NewSlotBean();
        bean.setResourceId(r.get().id());
        bean.setDate(io.askDate("Giorno").orElse(null));
        LocalTime start = io.askTime("Inizio").orElse(null);
        LocalTime end = io.askTime("Fine").orElse(null);
        bean.setTimes(start, end);
        bean.setCapacity(io.askInt("Capienza:").orElse(0));
        resources.createSlot(admin, bean);
        io.println("Slot creato.");
    }

    private void policy() throws AuthenticationException, NotFoundException, InvalidInputException {
        Optional<ResourceBean> r = pickResource();
        if (r.isEmpty()) {
            return;
        }
        PolicyBean current = policies.getPolicy(admin, r.get().id());
        io.println("Attuale: " + current.getPolicyType().getLabel() + ", finestra di conferma "
                + current.getConfirmationWindowMinutes() + " min");
        List<PolicyType> types = Arrays.asList(PolicyType.values());
        int t = io.choose("Nuovo criterio:", types, p -> p.getLabel() + DASH + p.getDescription());
        if (t < 0) {
            return;
        }
        PolicyBean bean = new PolicyBean();
        bean.setResourceId(r.get().id());
        bean.setPolicyType(types.get(t));
        bean.setConfirmationWindowMinutes(io.askInt("Finestra di conferma in minuti:").orElse(0));
        policies.savePolicy(admin, bean);
        io.println("Policy salvata.");
    }

    private void unassignedLog() throws AuthenticationException {
        List<UnassignedLogBean> logs = policies.listUnassigned(admin);
        if (logs.isEmpty()) {
            io.println("Nessun posto non assegnato.");
        }
        logs.forEach(l -> io.println(Formats.dateTime(l.loggedAt()) + DASH + l.resourceName()
                + (l.slotStart() == null ? "" : ", slot " + Formats.dateTime(l.slotStart())) + DASH + l.reason()));
    }

    private Optional<ResourceBean> pickResource() throws AuthenticationException {
        List<ResourceBean> list = resources.listResources(admin);
        int i = io.choose("Risorsa:", list, b -> b.name() + DASH + b.type() + " [" + b.policyLabel() + "]");
        return i < 0 ? Optional.empty() : Optional.of(list.get(i));
    }
}
