package rumu.booktalk.wishlist;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rumu.booktalk.book.Book;
import rumu.booktalk.book.BookRepository;
import rumu.booktalk.book.dto.BookResponse;
import rumu.booktalk.bookformat.BookFormat;
import rumu.booktalk.bookformat.BookFormatRepository;
import rumu.booktalk.bookformat.dto.BookFormatResponse;
import rumu.booktalk.category.dto.CategoryResponse;
import rumu.booktalk.exception.BookAlreadyInWishlistException;
import rumu.booktalk.exception.NotFoundException;
import rumu.booktalk.exception.WishListLimitExceededException;
import rumu.booktalk.user.User;
import rumu.booktalk.user.UserRepository;
import rumu.booktalk.wishlist.dto.WishListItemResponse;
import rumu.booktalk.wishlist.dto.WishListResponse;

import java.util.List;

/**
 * Handles wishlist related business logic
 */
@Service
@RequiredArgsConstructor
public class WishListService {

    private static final int MAX_WISHLIST_SIZE = 50;
    private final WishListRepository wishListRepository;
    private final BookRepository bookRepository;
    private final BookFormatRepository bookFormatRepository;
    private final UserRepository userRepository;

    /**
     * Used to add book in the wishlist
     */
    @Transactional
    public WishListItemResponse addToWishlist(Long userId, Long bookId) {

        User user = userRepository.findById(userId).orElseThrow(
                () -> new NotFoundException("User with id: " + userId + " not found")
        );
        Book book = bookRepository.findById(bookId).orElseThrow(
                () -> new NotFoundException("Book with id: " + bookId + " not found")
        );

        if(wishListRepository.existsByIdUserIdAndIdBookId(userId, bookId)) {
            throw new BookAlreadyInWishlistException(
                    "Book with id: " + bookId + " is already in Wishlist"
            );
        }

        long currentCount = wishListRepository.countByIdUserId(userId);

        if(currentCount >= MAX_WISHLIST_SIZE) {
            throw new WishListLimitExceededException(
                    "Threshold of Wishlist exceeded"
            );
        }

        WishList wishListEntry = new WishList(user, book);
        wishListRepository.save(wishListEntry);

        List<BookFormat> formats = bookFormatRepository
                .findByBook_BookIdIn(List.of(book.getBookId()));

        BookResponse bookResponse = toResponse(book, formats);

        return new WishListItemResponse(
                user.getUserId(),
                bookResponse,
                currentCount+1,
                MAX_WISHLIST_SIZE
        );
    }

    /**
     * Gets sorted list of books in the wishlist by bookTitle
     */
    @Transactional(readOnly = true)
    public WishListResponse getWishlist(Long userId) {
        User user = userRepository.findById(userId).orElseThrow(
                () -> new NotFoundException("User with id: " + userId + " not found")
        );

        List<WishList> booksInWishlist = wishListRepository
                .findAllByIdUserIdOrderByBook_BookTitleAsc(user.getUserId());

        List<Book> books = booksInWishlist.stream()
                .map(WishList::getBook)
                .toList();

        List<BookResponse> bookResponses = books.stream()
                .map(book -> {
                    List<BookFormat> formats = bookFormatRepository
                            .findByBook_BookIdIn(List.of(book.getBookId()));
                    return toResponse(book, formats);
                })
                .toList();

        long currentCount = booksInWishlist.size();

        return new WishListResponse(
                userId,
                bookResponses,
                currentCount,
                MAX_WISHLIST_SIZE
        );
    }

    /**
     * Used to delete book from wishlist
     */
    @Transactional
    public void deleteBookFromWishlist(Long userId, Long bookId) {

        User user = userRepository.findById(userId).orElseThrow(
                () -> new NotFoundException(
                        "User with id: " + userId + " not found"
                )
        );

        if(!wishListRepository.existsByIdUserIdAndIdBookId(userId, bookId)) {
            throw new NotFoundException(
                    "Book wish id " + bookId + " not found in Wishlist"
            );
        }

        wishListRepository.deleteByIdUserIdAndIdBookId(userId, bookId);
    }

    /**
     * helper method to generate a BookResponse
     */
    private BookResponse toResponse(
            Book book,
            List<BookFormat> formats
    ) {
        CategoryResponse categoryResponse = new CategoryResponse(
                book.getCategory().getCategoryId(),
                book.getCategory().getCategoryName()
        );

        List<BookFormatResponse> formatResponses = formats.stream()
                .map(format -> new BookFormatResponse(
                        format.getFormatId(),
                        format.getFormatType(),
                        format.getPrice(),
                        format.getStock()
                ))
                .toList();

        return new BookResponse(
                book.getBookId(),
                book.getBookTitle(),
                book.getBookAuthor(),
                book.getBookDescription(),
                categoryResponse,
                formatResponses
        );
    }
}
