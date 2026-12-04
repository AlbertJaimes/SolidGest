package com.puntosacopio.backend.dto;

// Misma forma que CrearPuntoRequest. La separamos en una clase distinta
// (en vez de reutilizar CrearPuntoRequest) porque, aunque hoy tengan
// los mismos campos, actualizar y crear son operaciones conceptualmente
// distintas y es común que con el tiempo diverjan (por ejemplo, si más
// adelante permites cambiar el "estado" solo al actualizar, no al crear)
public class ActualizarPuntoRequest extends CrearPuntoRequest {
}