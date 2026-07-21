package pe.edu.icpna.mvc;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@SpringBootTest
@AutoConfigureMockMvc
class MvcApplicationTest {
    @Autowired
    private MockMvc mvc;

    @Test
    void debeMostrarLandingPublica() throws Exception {
        mvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("index"));
    }

    @Test
    void debeMostrarFormularioDeLogin() throws Exception {
        mvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andExpect(view().name("auth/login"));
    }

    @Test
    void debeSolicitarLoginParaAdministracion() throws Exception {
        mvc.perform(get("/administracion"))
                .andExpect(status().is3xxRedirection());
    }

    @Test
    @WithMockUser(username = "admin.reservas", roles = "ADMINISTRADOR")
    void administradorDebeAccederASuPanel() throws Exception {
        mvc.perform(get("/administracion"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/panel"));
    }

    @Test
    @WithMockUser(username = "coord.lima", roles = "COORDINADOR")
    void coordinadorDebeAccederAGestionAcademica() throws Exception {
        mvc.perform(get("/coordinacion"))
                .andExpect(status().isOk())
                .andExpect(view().name("coordinador/panel"));
    }

    @Test
    @WithMockUser(username = "coord.lima", roles = "COORDINADOR")
    void coordinadorNoDebeAccederAAdministracion() throws Exception {
        mvc.perform(get("/administracion"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "admin.reservas", roles = "ADMINISTRADOR")
    void administradorDebeExportarReporteDeDemanda() throws Exception {
        mvc.perform(get("/administracion/reportes/exportar").param("tipo", "DEMANDA"))
                .andExpect(status().isOk());
    }
}
