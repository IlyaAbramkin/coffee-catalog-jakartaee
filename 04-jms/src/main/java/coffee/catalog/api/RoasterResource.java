package coffee.catalog.api;

import coffee.catalog.model.Roaster;
import coffee.catalog.service.CatalogException;
import coffee.catalog.service.RoasterService;
import jakarta.ejb.EJB;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;

@Path("/roasters")
@Produces({MediaType.APPLICATION_JSON, MediaType.APPLICATION_XML})
@Consumes({MediaType.APPLICATION_JSON, MediaType.APPLICATION_XML})
public class RoasterResource {
    private static final String NOT_FOUND = "Обжарщик не найден.";

    @EJB
    private RoasterService service;

    @GET
    public RoasterList list() {
        return new RoasterList(service.findAll());
    }

    @GET
    @Path("/{id}")
    public Response find(@PathParam("id") Long id) {
        Roaster roaster = service.find(id);
        if (roaster == null) {
            return ApiError.response(Response.Status.NOT_FOUND, NOT_FOUND);
        }
        return Response.ok(roaster).build();
    }

    @POST
    public Response create(Roaster roaster, @Context UriInfo uriInfo) {
        if (roaster == null) {
            return ApiError.response(Response.Status.BAD_REQUEST, "Передайте данные обжарщика.");
        }
        roaster.setId(null);
        try {
            service.save(roaster);
        } catch (CatalogException e) {
            return ApiError.response(Response.Status.BAD_REQUEST, e.getMessage());
        }
        return Response.created(uriInfo.getAbsolutePathBuilder().path(roaster.getId().toString()).build())
                .entity(roaster)
                .build();
    }

    @PUT
    @Path("/{id}")
    public Response update(@PathParam("id") Long id, Roaster roaster) {
        if (service.find(id) == null) {
            return ApiError.response(Response.Status.NOT_FOUND, NOT_FOUND);
        }
        if (roaster == null) {
            return ApiError.response(Response.Status.BAD_REQUEST, "Передайте данные обжарщика.");
        }
        roaster.setId(id);
        try {
            service.save(roaster);
        } catch (CatalogException e) {
            return ApiError.response(Response.Status.BAD_REQUEST, e.getMessage());
        }
        return Response.ok(roaster).build();
    }

    @DELETE
    @Path("/{id}")
    public Response delete(@PathParam("id") Long id) {
        try {
            service.delete(id);
        } catch (CatalogException e) {
            if (service.find(id) == null) {
                return ApiError.response(Response.Status.NOT_FOUND, NOT_FOUND);
            }
            return ApiError.response(Response.Status.CONFLICT, e.getMessage());
        }
        return Response.noContent().build();
    }
}
