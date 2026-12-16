var CURRENT_PAGE = 'CONTACTUS';


var isLoggedIn = localStorage.getItem("isLoggedIn");
var endUserDocumentId = localStorage.getItem("endUserDocumentId");

console.log(isLoggedIn, endUserDocumentId);

var userShopDocumentId = '';
var categoryInfo = ['All'];

console.log(userShopAuthId);
var QUERY_SHOP_INFO = firebase.firestore().collection('Shops');

$(document).ready(function () {

    QUERY_SHOP_INFO.doc(userShopAuthId).get().then((doc) => {
        $("#renderproductinfodata").empty();
        userShopDocumentId = doc.id;
        document.querySelector('.shop_name').innerHTML = doc.data().shopName;
        // $('#renderLocation').html(`
        //     <iframe
        //         width="600"
        //         height="450"
        //         frameborder="0" style="border:0"
        //         src="https://www.google.com/maps?ll=${doc.data().latitude},${doc.data().longitude}&z=16&t=m&hl=en&gl=IN&mapclient=embed" allowfullscreen >
        //     </iframe>`);
        document.getElementById('renderShopLogo').src = doc.data().shopLogo;
    }).then(() => {
        console.log(userShopDocumentId);
        QUERY_SHOP_INFO = QUERY_SHOP_INFO.doc(userShopDocumentId);
        renderContactUs(QUERY_SHOP_INFO);
    })

});


function renderContactUs(query) {
    query.get().then((doc) => {
        if (doc.exists) {
            console.log(doc.data());
            renderFunctionUrl(doc.data().facebook || '', doc.data().instagram || '', doc.data().youtube || '');
            document.getElementById('Shoplocation').innerHTML = `${doc.data().address || doc.data().location}`;
            document.getElementById('ShopContactNumber').innerHTML = `${doc.data().contactNumber}`;
            document.getElementById('ShopEmailAddress').innerHTML = `${doc.data().email}`;
            $("#footer-contact-info").html(`
                <div>${doc.data().address || doc.data().location}</div>
                <div>${doc.data().contactNumber}</div>
                <div>${doc.data().email}</div>
            `)
        } else {
            console.log("NTG");
        }
    })
}

function clickToSubmitREview() {
    var enterFullName = document.getElementById('enterFullName');
    var enterEmail = document.getElementById('enterEmail');
    var enterSubject = document.getElementById('enterSubject');
    var enterMessage = document.getElementById('enterMessage');
    
    console.log(userAuthenticationDocId)

    // Validation Checking 
    if (enterFullName.value === "") {
        alert("Please Enter Full Name!");
        return false;
    } else if (enterEmail.value === '') {
        alert("Invalid Email Address!");
        return false;
    } else if (enterSubject.value === '') {
        alert("Invalid Subject!");
        return false;
    } else if (enterMessage.value === '') {
        alert("Invalid Message!");
        return false;
    } else {
        document.getElementById('clickToSubmitREview').innerHTML = 'Submit<i class="fas fa-spinner fa-spin mx-2"></i>';
        firebase.firestore().collection("ReviesFromShopUsers").add({
            fullname: enterFullName.value,
            email: enterEmail.value,
            subject: enterSubject.value,
            message: enterMessage.value,
            storeAuthId: userAuthenticationDocId,
            storeDocId: userShopDocumentId,
            userDocID: endUserDocumentId || '',
            date: firebase.firestore.Timestamp.fromDate(new Date())
        }).then(() => {
            enterFullName.value = '';
            enterEmail.value = '';
            enterSubject.value = '';
            enterMessage.value = '';
            document.getElementById('clickToSubmitREview').innerHTML = 'Submit';
            alert("Review Submitted Successfully!")
            // window.location.reload();
        })
    }
  
  }
  

// https://www.google.com/maps?q=${lat.value},${lng.value}