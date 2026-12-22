package br.com.easyescala.company.service;

import br.com.easyescala.company.data.Department;
import br.com.easyescala.company.data.Establishment;
import java.util.List;

public record EstablishmentDetails(Establishment establishment, List<Department> departments) {
}
