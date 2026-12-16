
var UploadedProfileURL = '';

var queryParamsArrayP = window.location.search.substring(1).split("/" || "%2F");
var queryParamsP = {};
queryParamsArrayP.forEach(param => {
    var [key, value] = param.split("=" || "%3D");
    queryParamsP[key] = value;
});

// var userShopAuthId = queryParamsP['shop_id'];
console.log(queryParamsP['shop_id']);

var isLoggedIn = localStorage.getItem("isLoggedIn");
var endUserDocumentId = localStorage.getItem("endUserDocumentId");


$(document).ready(function () {

    var QUERY_SHOP_INFO = firebase.firestore().collection('Shops');
    QUERY_SHOP_INFO.doc(userShopAuthId).get().then((doc) => {
        userShopDocumentId = doc.id;
        document.title = doc.data().shopName;
        document.querySelector('.shop_name').innerHTML = doc.data().shopName;
        document.getElementById('renderShopLogo').src = doc.data().shopLogo;
    }).then(() => {

        QUERY_SHOP_INFO = QUERY_SHOP_INFO.doc(userShopAuthId);
        renderContactUs(QUERY_SHOP_INFO);
    })

    if (isLoggedIn) {
        if (endUserDocumentId) {
            firebase.firestore().collection('EndUsersInfo').doc(endUserDocumentId).get().then((doc) => {
                if (doc.exists) {
                    NO_Profile(doc.data().userProfilePic, doc.data().username, 'userProfilePic');
                    UploadedProfileURL = doc.data().userProfilePic || '';
                    document.title = doc.data().userName || '';
                    document.getElementById('userNameList').innerHTML = doc.data().username ? doc.data().username : '';
                    document.getElementById('userName').value = doc.data().username ? doc.data().username : '';
                    document.getElementById('userEmail').value = doc.data().email ? doc.data().email : '';
                    document.getElementById('usercontactNumber').value = doc.data().contact ? doc.data().contact : '';
                } else {
                    console.log("No data Founded")
                }
            })
        }
    } else {
        console.log("No...")
    }
})

function renderContactUs(query) {
    query.get().then((doc) => {
        if (doc.exists) {
            renderFunctionUrl(doc.data().facebook || '', doc.data().instagram || '', doc.data().youtube || '');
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


function displayImage() {
    var fileInput = document.getElementById('UploadUserProfile');
    var file = fileInput.files[0];

    if (file) {
        var storageRef = firebase.storage().ref();
        $('#userProfilePic').attr('src', 'https://media3.giphy.com/media/NgEAblIYpqSlwpj15O/giphy.gif?cid=6c09b952zbqcynkyb8npq8cusnnsa5nr3e6e4ydfhhes2km2&ep=v1_stickers_related&rid=giphy.gif&ct=s');
        var imageRef = storageRef.child('images/' + file.name);

        // Upload file
        imageRef.put(file).then(function (snapshot) {
            console.log('Image uploaded successfully!');
            // Get the download URL for the image
            imageRef.getDownloadURL().then(function (url) {
                UploadedProfileURL = url;
                console.log("UploadedProfileURL", UploadedProfileURL)
                // Update the image source with the download URL
                firebase.firestore().collection('EndUsersInfo').doc(endUserDocumentId).update({
                    userProfilePic: UploadedProfileURL
                })
                NO_Profile(UploadedProfileURL, document.getElementById('userNameList').innerHTML, 'enduserPhotoURL');
                $('#userProfilePic').attr('src', UploadedProfileURL);
            });
        }).catch(function (error) {
            console.error('Error uploading image: ', error);
        });
    }
}

function clickToUploadProfile() {
    $('#UploadUserProfile').click();
}

function clickUpdateProfile() {
    var userName = document.getElementById('userName');
    var userEmail = document.getElementById('userEmail');
    var usercontactNumber = document.getElementById('usercontactNumber');

    document.getElementById('updateProfile').innerHTML = '<i class="fa-solid fa-spinner fa-spin fa-lg"></i>';
    console.log("UploadedProfileURL", UploadedProfileURL)

    firebase.firestore().collection('EndUsersInfo').doc(endUserDocumentId).update({
        username: userName.value,
        // email: userEmail.value,
        contact: usercontactNumber.value,
        userProfilePic: UploadedProfileURL
    }).then(() => {
        Swal.fire("Updated", "Updated Successfully...!", "success").then(() => {
            document.getElementById('enduserPhotoURL').src = UploadedProfileURL;
            document.getElementById('updateProfile').innerHTML = 'Update Profile';
            UploadedProfileURL = '';
        })
    })

}


// function NO_Profile(params, params1) {

//     if (params !== "") {
//         document.getElementById("userProfilePic").src = params;
//     }
//     else {
//         var PriflePic;

//         var english = /^[A-Za-z0-9]*$/;
//         var check = params1

//         if (english.test(check.charAt(0)) == true) {
//             var UserName_Copy = (params1.match(/[a-zA-Z]/) || []).pop().toLowerCase();
//             switch (UserName_Copy.charAt(0).toLowerCase()) {

//                 case 'a':
//                     PriflePic = "./img/a.svg";
//                     break;

//                 case 'b':
//                     PriflePic = "./img/b.svg";
//                     break;

//                 case 'c':
//                     PriflePic = "./img/c.svg";
//                     break;

//                 case 'd':
//                     PriflePic = "./img/d.svg";
//                     break;

//                 case 'e':
//                     PriflePic = "./img/e.svg";
//                     break;

//                 case 'f':
//                     PriflePic = "./img/f.svg";
//                     break;

//                 case 'g':
//                     PriflePic = "./img/g.svg";
//                     break;

//                 case 'h':
//                     PriflePic = "./img/h.svg";
//                     break;

//                 case 'i':
//                     PriflePic = "./img/i.svg";
//                     break;

//                 case 'j':
//                     PriflePic = "./img/j.svg";
//                     break;

//                 case 'k':
//                     PriflePic = "./img/k.svg";
//                     break;

//                 case 'l':
//                     PriflePic = "./img/l.svg";
//                     break;

//                 case 'm':
//                     PriflePic = "./img/m.svg";
//                     break;

//                 case 'n':
//                     PriflePic = "./img/n.svg";
//                     break;

//                 case 'o':
//                     PriflePic = "./img/o.svg";
//                     break;

//                 case 'p':
//                     PriflePic = "./img/p.svg";
//                     break;

//                 case 'q':
//                     PriflePic = "./img/q.svg";
//                     break;

//                 case 'r':
//                     PriflePic = "./img/r.svg";
//                     break;

//                 case 's':
//                     PriflePic = "./img/s.svg";
//                     break;

//                 case 't':
//                     PriflePic = "./img/t.svg";
//                     break;

//                 case 'u':
//                     PriflePic = "./img/u.svg";
//                     break;

//                 case 'v':
//                     PriflePic = "./img/v.svg";
//                     break;

//                 case 'w':
//                     PriflePic = "./img/w.svg";
//                     break;

//                 case 'x':
//                     PriflePic = "./img/x.svg";
//                     break;

//                 case 'y':
//                     PriflePic = "./img/y.svg";
//                     break;

//                 case 'z':
//                     PriflePic = "./img/z.svg";
//                     break;

//             }
//         }
//         else {
//             PriflePic = "./img/person.svg";
//         }
//         document.getElementById("userProfilePic").src = PriflePic;

//     }
// }


function SignOut() {
    document.getElementById('SignOut').innerHTML = '<i class="fas fa-spinner fa-spin fa-lg mx-2"></i> Sign Out';
    Swal.fire({
        title: "Are you sure?",
        text: "You want to sign out",
        icon: "warning",
        showCancelButton: true,
        confirmButtonColor: "#3085d6",
        cancelButtonColor: "#d33",
        confirmButtonText: "Yes, sign out"
    }).then((result) => {
        if (result.isConfirmed) {
            firebase.auth().signOut().then(() => {
                // Sign-out successful.
                localStorage.removeItem('isLoggedIn');
                localStorage.removeItem('endUserDocumentId');
                window.location.href = `./index.html?shop_id=${queryParamsP['shop_id']}`;
                Swal.fire({
                    title: "Signed out!",
                    text: "You have been signed out successfully",
                    icon: "success"
                });
                document.getElementById('SignOut').innerHTML = '<i class="fas fa-sign-out-alt fa-lg mx-2"></i> Sign Out';
            }).catch((error) => {
                // An error happened.
                document.getElementById('SignOut').innerHTML = '<i class="fas fa-sign-out-alt fa-lg mx-2"></i> Sign Out';
                console.error("Sign out error:", error);
                Swal.fire({
                    title: "Error!",
                    text: "An error occurred while signing out",
                    icon: "error"
                });
            });
        }
    });
}

