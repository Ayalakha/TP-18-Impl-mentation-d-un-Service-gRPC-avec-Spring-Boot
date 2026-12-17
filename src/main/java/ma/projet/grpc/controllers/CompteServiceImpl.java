package ma.projet.grpc.controllers;

import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import ma.projet.grpc.services.CompteService;
import ma.projet.grpc.stubs.*;
import net.devh.boot.grpc.server.service.GrpcService;

import java.util.List;

/**
 * Service gRPC (étape 6) : délègue l'accès aux données à la couche Service / Repository (JPA + H2).
 */
@GrpcService
public class CompteServiceImpl extends CompteServiceGrpc.CompteServiceImplBase {

    private final CompteService compteService;

    public CompteServiceImpl(CompteService compteService) {
        this.compteService = compteService;
    }

    @Override
    public void allComptes(GetAllComptesRequest request, StreamObserver<GetAllComptesResponse> responseObserver) {
        List<Compte> comptes = compteService.findAllComptes().stream()
                .map(this::toGrpc)
                .toList();

        responseObserver.onNext(GetAllComptesResponse.newBuilder().addAllComptes(comptes).build());
        responseObserver.onCompleted();
    }

    @Override
    public void compteById(GetCompteByIdRequest request, StreamObserver<GetCompteByIdResponse> responseObserver) {
        var compte = compteService.findCompteById(request.getId());
        if (compte == null) {
            // onError termine l'appel : il ne faut pas appeler onCompleted ensuite
            responseObserver.onError(Status.NOT_FOUND
                    .withDescription("Compte non trouvé : " + request.getId())
                    .asRuntimeException());
            return;
        }
        responseObserver.onNext(GetCompteByIdResponse.newBuilder().setCompte(toGrpc(compte)).build());
        responseObserver.onCompleted();
    }

    @Override
    public void totalSolde(GetTotalSoldeRequest request, StreamObserver<GetTotalSoldeResponse> responseObserver) {
        var comptes = compteService.findAllComptes();
        int count = comptes.size();
        float sum = 0;
        for (var compte : comptes) {
            sum += compte.getSolde();
        }
        float average = count > 0 ? sum / count : 0;

        SoldeStats stats = SoldeStats.newBuilder()
                .setCount(count)
                .setSum(sum)
                .setAverage(average)
                .build();

        responseObserver.onNext(GetTotalSoldeResponse.newBuilder().setStats(stats).build());
        responseObserver.onCompleted();
    }

    @Override
    public void saveCompte(SaveCompteRequest request, StreamObserver<SaveCompteResponse> responseObserver) {
        CompteRequest compteReq = request.getCompte();

        var compte = new ma.projet.grpc.entities.Compte();
        compte.setSolde(compteReq.getSolde());
        compte.setDateCreation(compteReq.getDateCreation());
        compte.setType(compteReq.getType().name());

        var savedCompte = compteService.saveCompte(compte);

        responseObserver.onNext(SaveCompteResponse.newBuilder().setCompte(toGrpc(savedCompte)).build());
        responseObserver.onCompleted();
    }

    /** Conversion entité JPA -> message Protobuf. */
    private Compte toGrpc(ma.projet.grpc.entities.Compte compte) {
        return Compte.newBuilder()
                .setId(compte.getId())
                .setSolde(compte.getSolde())
                .setDateCreation(compte.getDateCreation() != null ? compte.getDateCreation() : "")
                .setType(TypeCompte.valueOf(compte.getType()))
                .build();
    }
}
