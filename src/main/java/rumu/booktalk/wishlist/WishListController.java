package rumu.booktalk.wishlist;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import rumu.booktalk.wishlist.dto.WishListItemResponse;
import rumu.booktalk.wishlist.dto.WishListResponse;

@RestController
@RequestMapping("/api/wishlist")
@RequiredArgsConstructor
public class WishListController {

    private final WishListService wishListService;
    private final WishListRepository wishListRepository;

    /**
     * Add books in the wishlist of a user
     */
    @PostMapping("/{bookId}")
    public ResponseEntity<WishListItemResponse> addToWishlist(
            @PathVariable Long bookId,
            @AuthenticationPrincipal String stringUserId
    ) {

        Long userId = Long.valueOf(stringUserId);

        WishListItemResponse response = wishListService.addToWishlist(userId, bookId);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Gets sorted list of books in the wishlist of a user
     */
    @GetMapping
    public ResponseEntity<WishListResponse> getWishList(
            @AuthenticationPrincipal String stringUserId
    ) {

        Long userId = Long.valueOf(stringUserId);
        return ResponseEntity.ok(wishListService.getWishlist(userId));
    }

    /**
     * Deletes book from the wishlist of a user
     */
    @DeleteMapping("/{bookId}")
    public ResponseEntity<Void> deleteBookInWishlist(
            @AuthenticationPrincipal String stringUserId,
            @PathVariable Long bookId
    ) {
        Long userId = Long.valueOf(stringUserId);
        wishListService.deleteBookFromWishlist(userId, bookId);
        return ResponseEntity.noContent().build();
    }
}
