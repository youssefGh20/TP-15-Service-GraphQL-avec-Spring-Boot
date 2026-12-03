package com.example.banque_service;

import com.example.banque_service.entities.Compte;
import com.example.banque_service.entities.TypeCompte;
import com.example.banque_service.repositories.CompteRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.graphql.test.autoconfigure.tester.AutoConfigureGraphQlTester;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.graphql.execution.ErrorType;
import org.springframework.graphql.test.tester.GraphQlTester;

import java.util.Date;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@AutoConfigureGraphQlTester
class GraphQLExceptionHandlerTests {

    @Autowired
    private GraphQlTester graphQlTester;

    @Autowired
    private CompteRepository compteRepository;

    @BeforeEach
    void setUp() {
        compteRepository.deleteAll();
    }

    @Test
    void compteByIdNotFoundReturnsResolvedGraphQLError() {
        graphQlTester.document("""
                        query {
                            compteById(id: 999) {
                                id
                                solde
                            }
                        }
                        """)
                .execute()
                .errors()
                .satisfy(errors -> {
                    assertThat(errors).hasSize(1);
                    assertThat(errors.get(0).getMessage()).isEqualTo("Compte 999 not found");
                    assertThat(errors.get(0).getErrorType()).isEqualTo(ErrorType.NOT_FOUND);
                });
    }

    @Test
    void allComptesAndTotalSoldeReturnSavedComptes() {
        compteRepository.save(new Compte(null, 150.0, new Date(), TypeCompte.COURANT));
        compteRepository.save(new Compte(null, 250.0, new Date(), TypeCompte.EPARGNE));

        graphQlTester.document("""
                        query {
                            allComptes {
                                id
                                solde
                                type
                            }
                            totalSolde {
                                count
                                sum
                                average
                            }
                        }
                        """)
                .execute()
                .path("allComptes")
                .entityList(Compte.class)
                .hasSize(2)
                .path("totalSolde.count").entity(Integer.class).isEqualTo(2)
                .path("totalSolde.sum").entity(Double.class).isEqualTo(400.0)
                .path("totalSolde.average").entity(Double.class).isEqualTo(200.0);
    }
}
