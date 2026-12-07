package com.nicky.config;

import com.nicky.cotizacion.CotizacionAdapter;
import com.nicky.model.recargo.MotorRecargos;
import com.nicky.usecase.cotizador.CotizarVehiculoUseCase;
import com.nicky.usecase.cotizador.ObtenerCotizacionesUseCase;
import com.nicky.usecase.cotizador.ObtenerReporteCotizacionesUseCase;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class BeanConfiguration {

    @Bean
    public CotizarVehiculoUseCase cotizarVehiculoUseCase(CotizadorProperties properties) {
        return new CotizarVehiculoUseCase(MotorRecargos.estandar(), new CotizacionAdapter(), properties.tasaBase());
    }

    @Bean
    public ObtenerCotizacionesUseCase obtenerCotizacionesUseCase() {
        return new ObtenerCotizacionesUseCase(new CotizacionAdapter());
    }

    @Bean
    public ObtenerReporteCotizacionesUseCase obtenerReporteCotizacionesUseCase() {
        return new ObtenerReporteCotizacionesUseCase(new CotizacionAdapter());
    }
}
