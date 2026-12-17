package ma.projet.grpc;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import io.grpc.Status;
import io.grpc.StatusRuntimeException;
import ma.projet.grpc.stubs.*;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

/** Test de bout en bout : démarre l'application et appelle le service via un vrai client gRPC. */
@SpringBootTest(properties = {"grpc.server.port=9191", "server.port=0"})
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class CompteServiceGrpcTest {

    private ManagedChannel channel;
    private CompteServiceGrpc.CompteServiceBlockingStub stub;

    @BeforeAll
    void setUp() {
        channel = ManagedChannelBuilder.forAddress("localhost", 9191).usePlaintext().build();
        stub = CompteServiceGrpc.newBlockingStub(channel);
    }

    @AfterAll
    void tearDown() {
        channel.shutdownNow();
    }

    @Test
    void scenarioComplet() {
        Compte c1 = stub.saveCompte(SaveCompteRequest.newBuilder()
                .setCompte(CompteRequest.newBuilder()
                        .setSolde(1000).setDateCreation("2026-12-17").setType(TypeCompte.COURANT))
                .build()).getCompte();
        stub.saveCompte(SaveCompteRequest.newBuilder()
                .setCompte(CompteRequest.newBuilder()
                        .setSolde(3000).setDateCreation("2026-12-17").setType(TypeCompte.EPARGNE))
                .build());

        assertFalse(c1.getId().isEmpty());

        assertEquals(2, stub.allComptes(GetAllComptesRequest.getDefaultInstance()).getComptesCount());

        Compte trouve = stub.compteById(GetCompteByIdRequest.newBuilder().setId(c1.getId()).build()).getCompte();
        assertEquals(c1, trouve);

        SoldeStats stats = stub.totalSolde(GetTotalSoldeRequest.getDefaultInstance()).getStats();
        assertEquals(2, stats.getCount());
        assertEquals(4000f, stats.getSum());
        assertEquals(2000f, stats.getAverage());

        StatusRuntimeException ex = assertThrows(StatusRuntimeException.class,
                () -> stub.compteById(GetCompteByIdRequest.newBuilder().setId("inexistant").build()));
        assertEquals(Status.Code.NOT_FOUND, ex.getStatus().getCode());
    }
}
