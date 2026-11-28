package com.smart.drop.finance.config;

import com.smart.drop.finance.infrastructure.persistence.jpa.entities.SubscriptionPlanEntity;
import com.smart.drop.finance.infrastructure.persistence.jpa.entities.WalletEntity;
import com.smart.drop.finance.infrastructure.persistence.jpa.repositories.SubscriptionPlanJpaRepository;
import com.smart.drop.finance.infrastructure.persistence.jpa.repositories.WalletJpaRepository;
import com.smart.drop.planning.infrastructure.persistence.jpa.entities.CarrierEntity;
import com.smart.drop.planning.infrastructure.persistence.jpa.entities.RouteEntity;
import com.smart.drop.planning.infrastructure.persistence.jpa.repositories.CarrierJpaRepository;
import com.smart.drop.planning.infrastructure.persistence.jpa.repositories.RouteJpaRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Component
public class FinanceDataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(FinanceDataInitializer.class);

    private final SubscriptionPlanJpaRepository planRepository;
    private final WalletJpaRepository walletRepository;
    private final CarrierJpaRepository carrierRepository;
    private final RouteJpaRepository routeRepository;

    public FinanceDataInitializer(
            SubscriptionPlanJpaRepository planRepository,
            WalletJpaRepository walletRepository,
            CarrierJpaRepository carrierRepository,
            RouteJpaRepository routeRepository
    ) {
        this.planRepository = planRepository;
        this.walletRepository = walletRepository;
        this.carrierRepository = carrierRepository;
        this.routeRepository = routeRepository;
    }

    @Override
    public void run(String... args) {
        seedPlans();
        seedWallets();
        seedLogistics();
    }

    private void seedPlans() {
        if (planRepository.count() > 0) {
            return;
        }

        planRepository.save(createPlan("Home Basic", "Monitoreo residencial hasta 2 cisternas y alertas de fuga nocturna.", new BigDecimal("29.90"), 30));
        planRepository.save(createPlan("Brewer Pro", "Control térmico y pH para microcervecerías hasta 10 tanques + reportes SENASA.", new BigDecimal("149.90"), 30));
        planRepository.save(createPlan("Enterprise Plant", "Flota ilimitada de tanques, SLA prioritario y despacho logístico automático.", new BigDecimal("399.00"), 30));
        log.info("[Finance Service] Sembrados 3 planes SaaS iniciales.");
    }

    private void seedWallets() {
        if (walletRepository.count() > 0) {
            return;
        }

        walletRepository.save(createWallet(1, new BigDecimal("180.00")));
        walletRepository.save(createWallet(2, new BigDecimal("950.00")));
        log.info("[Finance Service] Sembradas billeteras iniciales para usuarios demo.");
    }

    private void seedLogistics() {
        if (carrierRepository.count() > 0) {
            return;
        }

        CarrierEntity c1 = carrierRepository.save(createCarrier("AquaExpress Cisternas Lima", "+51 987 654 321", "ACTIVE"));
        CarrierEntity c2 = carrierRepository.save(createCarrier("HidroLogística Sur SAC", "+51 945 112 880", "ACTIVE"));

        if (routeRepository.count() == 0) {
            routeRepository.save(createRoute("Planta Potabilizadora Callao", "Miraflores - Residencial SmartDrop", new BigDecimal("18.40"), new BigDecimal("42.00"), c1, "IN_TRANSIT"));
            routeRepository.save(createRoute("Estación Distribución Ate", "Planta Cerveza Bohórquez - Surco", new BigDecimal("14.20"), new BigDecimal("35.00"), c2, "SCHEDULED"));
        }
        log.info("[Finance Service] Sembrados 2 transportistas y 2 rutas logísticas iniciales.");
    }

    private SubscriptionPlanEntity createPlan(String name, String desc, BigDecimal price, int duration) {
        SubscriptionPlanEntity plan = new SubscriptionPlanEntity();
        plan.setName(name);
        plan.setDescription(desc);
        plan.setPrice(price);
        plan.setDuration(duration);
        plan.setCreatedAt(LocalDateTime.now());
        return plan;
    }

    private WalletEntity createWallet(int userId, BigDecimal balance) {
        WalletEntity wallet = new WalletEntity();
        wallet.setUserId(userId);
        wallet.setBalance(balance);
        return wallet;
    }

    private CarrierEntity createCarrier(String name, String phone, String status) {
        CarrierEntity carrier = new CarrierEntity();
        carrier.setName(name);
        carrier.setContactPhone(phone);
        carrier.setStatus(status);
        return carrier;
    }

    private RouteEntity createRoute(String origin, String destination, BigDecimal km, BigDecimal minutes, CarrierEntity carrier, String status) {
        RouteEntity route = new RouteEntity();
        route.setOrigin(origin);
        route.setDestination(destination);
        route.setDistanceKm(km);
        route.setEstimatedTime(minutes);
        route.setAssignedCarrier(carrier);
        route.setStatus(status);
        route.setCreatedAt(LocalDateTime.now());
        return route;
    }
}
