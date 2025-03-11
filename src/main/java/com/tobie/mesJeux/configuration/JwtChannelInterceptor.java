package com.tobie.mesJeux.configuration;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
// import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Component;

import com.tobie.mesJeux.events.UserDisconnectEvent;
import com.tobie.mesJeux.models.User;
import com.tobie.mesJeux.salon.services.SalonService;
import com.tobie.mesJeux.services.UserService;

import lombok.AllArgsConstructor;

@Component
@AllArgsConstructor
public class JwtChannelInterceptor implements ChannelInterceptor {

    private final JwtService jwtService;
    private final UserDetailsService userDetailsService;
    private final UserService userService;
    private final SalonService salonService;
    private final ApplicationEventPublisher applicationEventPublisher;
    // private final SimpMessagingTemplate simpMessagingTemplate;

    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {

        final String username;
        final String jwt;

        System.out.println("JE PASSE PAR LA MERDE");

        StompHeaderAccessor accessor = StompHeaderAccessor.wrap(message);
        
        if (!StompCommand.DISCONNECT.equals(accessor.getCommand())) {
            // Accédez aux en-têtes et récupérez les paramètres de la requête
            System.out.println("la");
            jwt = accessor.getNativeHeader("Authorization").get(0).substring(7);
            System.out.println("la1");
            username = jwtService.extractUsername(jwt);
            System.out.println("la2");
            UserDetails userDetails = this.userDetailsService.loadUserByUsername(username);
            System.out.println("la3");
            if (!jwtService.isTokenValid(jwt, userDetails)){
                System.out.println("la4");
                throw new RuntimeException("Invalid token");
            }
            System.out.println("je passe la");
            accessor.setUser(new UsernamePasswordAuthenticationToken(username, null, userDetails.getAuthorities()));
            // System.out.println(accessor);
            System.out.println("ICI AUSSI C'EST BON");
            if (StompCommand.SUBSCRIBE.equals(accessor.getCommand())) {
                if (accessor.getDestination().substring(0, 16).equals("/ws/games/salon/")){
                    System.out.println("ok la j'en sais plus");
                    if (!salonService.isOkSubscribe(username, accessor.getDestination().substring(16, 22))){
                        System.out.println("et forcement");
                        throw new RuntimeException("Impossible subscribe channel for" + username);
                    }
                }
            }
        }
        System.out.println("debut resumer");
        System.out.println(accessor);
        System.out.println(message);
        System.out.println("fin resume");
        return MessageBuilder.createMessage(message.getPayload(), accessor.getMessageHeaders());
    }

    @Override
    public void postSend(Message<?> message, MessageChannel channel, boolean sent) {

        final String jwt;

        StompHeaderAccessor accessor = StompHeaderAccessor.wrap(message);
        
        if (StompCommand.SUBSCRIBE.equals(accessor.getCommand())) {
            System.out.println("je suis dans le post la");
            if (accessor.getDestination().substring(0, 16).equals("/ws/games/salon/")){
                System.out.println("je suis passer par la");
                jwt = accessor.getNativeHeader("Authorization").get(0).substring(7);
                // TODO check si deja pas un user sur le channel de celui ci et le deconnecté si c'est le cas. Une connexion par channel joueur MAX !!!
                salonService.addJoueurSalon(accessor.getDestination().substring(16, 22), jwtService.extractUsername(jwt), accessor.getSessionId());
                System.out.println("je suis passer par la fin");
            }
            
            // Envoyer un message à tous les clients abonnés lorsque quelqu'un se subscribe
            // (Vous pouvez personnaliser le message selon vos besoins)
            // simpMessagingTemplate.convertAndSend(accessor.getDestination(), "Nouveau client connecté: " + sessionId);
        }else if (StompCommand.DISCONNECT.equals(accessor.getCommand())){
            User user = userService.getUserBySessionId(accessor.getSessionId());
            applicationEventPublisher.publishEvent(new UserDisconnectEvent(this, user));
            // salonService.disconnect(user.getUsername(), user.getSalonID());
        }
        // return message
    }
}