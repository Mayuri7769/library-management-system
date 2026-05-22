package com.example.library.seed;

import com.example.library.domain.Book;
import com.example.library.domain.Member;
import com.example.library.domain.enums.MemberStatus;
import com.example.library.repository.BookRepository;
import com.example.library.repository.MemberRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initData(BookRepository bookRepository,
                               MemberRepository memberRepository) {

        return args -> {

            // Add sample books
            if (bookRepository.count() == 0) {
                Book book1 = new Book();
                book1.setTitle("Clean Code");
                book1.setAuthor("Robert C. Martin");
                book1.setIsbn("9780132350884");
                book1.setCategory("Programming");
                book1.setTotalCopies(5);
                book1.setAvailableCopies(5);
                book1.setShelfLocation("A1");

                bookRepository.save(book1);

                Book book2 = new Book();
                book2.setTitle("Effective Java");
                book2.setAuthor("Joshua Bloch");
                book2.setIsbn("9780134685991");
                book2.setCategory("Java");
                book2.setTotalCopies(3);
                book2.setAvailableCopies(3);
                book2.setShelfLocation("B2");

                bookRepository.save(book2);

                Book book3 = new Book();
                book3.setTitle("Spring in Action");
                book3.setAuthor("Craig Walls");
                book3.setIsbn("9781617294945");
                book3.setCategory("Spring Boot");
                book3.setTotalCopies(4);
                book3.setAvailableCopies(4);
                book3.setShelfLocation("C1");

                bookRepository.save(book3);


            }

            // Add sample members
            if (memberRepository.count() == 0) {

                Member member1 = new Member();
                member1.setName("John Doe");
                member1.setEmail("john@example.com");
                member1.setStatus(MemberStatus.ACTIVE);

                memberRepository.save(member1);

                Member member2 = new Member();
                member2.setName("Alice Smith");
                member2.setEmail("alice@example.com");
                member2.setStatus(MemberStatus.ACTIVE);

                memberRepository.save(member2);

                Member member3 = new Member();
                member3.setName("Michael Johnson");
                member3.setEmail("michael@example.com");
                member3.setStatus(MemberStatus.INACTIVE);

                memberRepository.save(member3);
            }

            System.out.println("Sample data inserted successfully!");
        };
    }
}