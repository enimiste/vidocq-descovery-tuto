module com.acme.todo {
    requires static java.compiler; // vidocq:rest-cassini
    requires io.vidocq.runtime.extensions.jakartaee.core.cassini; // vidocq:rest-cassini
    requires jakarta.cdi; // vidocq:rest-cassini
    requires jakarta.inject; // vidocq:rest-cassini
    requires jakarta.ws.rs; // vidocq:rest-cassini
    requires jakarta.json.bind; // vidocq:rest-cassini
    requires io.vidocq.cassini.api; // vidocq:rest-cassini
    opens com.acme.todo; // vidocq:rest-cassini
    requires io.vidocq.runtime.extensions.jakartaee.web.foy; // vidocq:servlet-foy
    requires jakarta.servlet;
    requires io.vidocq.foy.api;
    requires io.vidocq.runtime.extensions.jakartaee.web.kerckhoffs; // vidocq:security-kerckhoffs
}
